package com.stommarket24.service;

import com.stommarket24.web.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.Iterator;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * Turns an uploaded product photo into the site's standard product image — the same look as the
 * catalogue photos made by {@link ProductPhotoImporter}: a 1200×1200 JPEG, product centred on white
 * with even margins, so it sits on the white product cards and product page like every other photo.
 *
 * <ul>
 *   <li>Phone photos are turned upright (EXIF orientation); transparent PNGs are put on white.</li>
 *   <li>Light, plain backdrop (white sheet, grey table, light wall — the usual phone shot of a product):
 *       white balance on the backdrop so it turns pure white, margins trimmed, product centred on a white
 *       square with the same margins as the catalogue photos; the soft natural shadow stays.</li>
 *   <li>Any other photo (busy or dark background): gentle auto-levels and a centre crop to a square.</li>
 * </ul>
 *
 * <p>Plain Java2D, no ML models or external services. Built for a 1 GB server: big images are
 * subsampled while decoding (never more than ~{@value #MAX_DECODE}px per side in memory) and only one
 * photo is processed at a time.
 */
@Component
public class ProductPhotoStyler {
    static final int MAX_DECODE = 2000;
    private static final long MAX_PIXELS = 100_000_000L; // refuse absurd dimensions (decompression bombs)
    private final Semaphore oneAtATime = new Semaphore(1);

    /** Returns the styled JPEG. Throws 400 image_unreadable if the bytes are not a supported image. */
    public byte[] style(byte[] upload) {
        try {
            if (!oneAtATime.tryAcquire(60, TimeUnit.SECONDS)) throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "busy");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "busy");
        }
        try {
            BufferedImage src = decode(upload);
            src = upright(src, ExifOrientation.read(upload));
            return ProductPhotoImporter.jpeg(style(src));
        } catch (ApiException e) {
            throw e;
        } catch (Exception | OutOfMemoryError e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "image_unreadable");
        } finally {
            oneAtATime.release();
        }
    }

    /** The pure image step (exposed for tests). */
    static BufferedImage style(BufferedImage src) {
        BufferedImage img = onWhite(src);
        int[] bg = plainBackground(img);
        if (bg != null) return ProductPhotoImporter.onWhiteSquare(whitenBackground(img, bg));
        return ProductPhotoImporter.squareCrop(autoLevels(img));
    }

    /**
     * Light, plain backdrop (white sheet, grey table, light wall — also with a soft gradient)? Returns its
     * median colour, or null for a busy or dark background. Plain = at least 80% of the outer border is
     * within a small distance of the median, and the median is light and nearly neutral.
     */
    static int[] plainBackground(BufferedImage img) {
        java.util.List<Integer> border = borderPixels(img);
        int[] med = new int[3];
        for (int c = 0; c < 3; c++) {
            int shift = 16 - 8 * c;
            int[] hist = new int[256];
            for (int rgb : border) hist[(rgb >> shift) & 255]++;
            med[c] = percentile(hist, border.size(), 0.5);
        }
        int min = Math.min(med[0], Math.min(med[1], med[2])), max = Math.max(med[0], Math.max(med[1], med[2]));
        if (min < 150 || max - min > 30) return null;
        int close = 0;
        for (int rgb : border) {
            int d = Math.abs(((rgb >> 16) & 255) - med[0]) + Math.abs(((rgb >> 8) & 255) - med[1]) + Math.abs((rgb & 255) - med[2]);
            if (d <= 45) close++;
        }
        return close >= border.size() * 0.8 ? med : null;
    }

    /**
     * White balance on the backdrop: each channel is scaled so the backdrop becomes white (this also
     * removes a colour cast), then near-white tones are rolled off to pure white so the photo melts
     * into the white product cards. The product and its soft natural shadow are kept.
     */
    static BufferedImage whitenBackground(BufferedImage img, int[] bg) {
        int[][] map = new int[3][256];
        for (int c = 0; c < 3; c++) {
            float gain = Math.min(1.7f, 255f / Math.max(1, bg[c]));
            for (int v = 0; v < 256; v++) {
                float x = v * gain;
                if (x >= 243) x = 255;
                else if (x > 228) x = 228 + (x - 228) * (255 - 228) / (243f - 228); // smooth roll-off to white
                map[c][v] = clamp(Math.round(x));
            }
        }
        int w = img.getWidth(), h = img.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int rgb = img.getRGB(x, y);
                out.setRGB(x, y, (map[0][(rgb >> 16) & 255] << 16) | (map[1][(rgb >> 8) & 255] << 8) | map[2][rgb & 255]);
            }
        }
        return out;
    }

    private static java.util.List<Integer> borderPixels(BufferedImage img) {
        int w = img.getWidth(), h = img.getHeight();
        int band = Math.max(1, Math.min(w, h) / 50);
        int step = Math.max(1, Math.max(w, h) / 400);
        java.util.List<Integer> px = new java.util.ArrayList<>();
        for (int x = 0; x < w; x += step) {
            for (int d = 0; d < band; d++) { px.add(img.getRGB(x, d)); px.add(img.getRGB(x, h - 1 - d)); }
        }
        for (int y = 0; y < h; y += step) {
            for (int d = 0; d < band; d++) { px.add(img.getRGB(d, y)); px.add(img.getRGB(w - 1 - d, y)); }
        }
        return px;
    }

    /** Decodes with subsampling so that the decoded image never exceeds MAX_DECODE px per side. */
    static BufferedImage decode(byte[] bytes) throws Exception {
        try (ImageInputStream in = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            Iterator<ImageReader> readers = in == null ? null : ImageIO.getImageReaders(in);
            if (readers == null || !readers.hasNext()) throw new ApiException(HttpStatus.BAD_REQUEST, "image_unreadable");
            ImageReader reader = readers.next();
            try {
                reader.setInput(in, true, true);
                int w = reader.getWidth(0), h = reader.getHeight(0);
                if (w <= 0 || h <= 0 || (long) w * h > MAX_PIXELS) throw new ApiException(HttpStatus.BAD_REQUEST, "image_too_large");
                int step = Math.max(1, (int) Math.ceil(Math.max(w, h) / (double) MAX_DECODE));
                ImageReadParam param = reader.getDefaultReadParam();
                param.setSourceSubsampling(step, step, 0, 0);
                BufferedImage img = reader.read(0, param);
                if (img == null) throw new ApiException(HttpStatus.BAD_REQUEST, "image_unreadable");
                return img;
            } finally {
                reader.dispose();
            }
        }
    }

    /** Transparent areas become white; any colour model becomes plain RGB. */
    static BufferedImage onWhite(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, out.getWidth(), out.getHeight());
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return out;
    }

    /**
     * Stretches brightness so the darkest 0.5% / brightest 0.5% of pixels reach black / white. Limited
     * so that it only corrects a grey-ish background or a dim shot and never changes the product's colours.
     */
    static BufferedImage autoLevels(BufferedImage img) {
        int[] hist = new int[256];
        int w = img.getWidth(), h = img.getHeight(), total = 0;
        int step = Math.max(1, (int) Math.sqrt((double) w * h / 250_000)); // a sample is enough
        for (int y = 0; y < h; y += step) {
            for (int x = 0; x < w; x += step) {
                hist[luma(img.getRGB(x, y))]++;
                total++;
            }
        }
        int lo = percentile(hist, total, 0.005), hi = percentile(hist, total, 0.995);
        lo = Math.min(lo, 30);           // never crush more than a little shadow
        hi = Math.max(hi, 215);          // never blow out more than a light-grey background
        if (lo == 0 && hi == 255) return img;
        int[] map = new int[256];
        for (int v = 0; v < 256; v++) map[v] = clamp(Math.round((v - lo) * 255f / (hi - lo)));
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int rgb = img.getRGB(x, y);
                out.setRGB(x, y, (map[(rgb >> 16) & 255] << 16) | (map[(rgb >> 8) & 255] << 8) | map[rgb & 255]);
            }
        }
        return out;
    }

    /** Applies the EXIF orientation (1..8) so the photo is upright. */
    static BufferedImage upright(BufferedImage img, int orientation) {
        if (orientation <= 1 || orientation > 8) return img;
        int w = img.getWidth(), h = img.getHeight();
        AffineTransform t = new AffineTransform();
        boolean swap = orientation >= 5;
        switch (orientation) {
            case 2 -> { t.translate(w, 0); t.scale(-1, 1); }
            case 3 -> { t.translate(w, h); t.rotate(Math.PI); }
            case 4 -> { t.translate(0, h); t.scale(1, -1); }
            case 5 -> { t.rotate(Math.PI / 2); t.scale(1, -1); }
            case 6 -> { t.translate(h, 0); t.rotate(Math.PI / 2); }
            case 7 -> { t.scale(-1, 1); t.translate(-h, 0); t.translate(0, w); t.rotate(3 * Math.PI / 2); }
            case 8 -> { t.translate(0, w); t.rotate(3 * Math.PI / 2); }
            default -> { return img; }
        }
        BufferedImage out = new BufferedImage(swap ? h : w, swap ? w : h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, out.getWidth(), out.getHeight());
        g.drawImage(img, new AffineTransformOp(t, AffineTransformOp.TYPE_NEAREST_NEIGHBOR), 0, 0);
        g.dispose();
        return out;
    }

    private static int luma(int rgb) {
        return (((rgb >> 16) & 255) * 299 + ((rgb >> 8) & 255) * 587 + (rgb & 255) * 114) / 1000;
    }

    private static int percentile(int[] hist, int total, double q) {
        long target = Math.round(total * q), seen = 0;
        for (int v = 0; v < 256; v++) {
            seen += hist[v];
            if (seen > target) return v;
        }
        return 255;
    }

    private static int clamp(int v) { return v < 0 ? 0 : Math.min(255, v); }

    /** Minimal JPEG EXIF reader: only the Orientation tag (0x0112). Returns 1 when absent. */
    static final class ExifOrientation {
        static int read(byte[] b) {
            try {
                if (b.length < 4 || (b[0] & 255) != 0xFF || (b[1] & 255) != 0xD8) return 1;
                int i = 2;
                while (i + 4 < b.length && (b[i] & 255) == 0xFF) {
                    int marker = b[i + 1] & 255, len = u16(b, i + 2, false);
                    if (marker == 0xDA) return 1; // image data starts: no EXIF
                    if (marker == 0xE1 && i + 10 < b.length && b[i + 4] == 'E' && b[i + 5] == 'x' && b[i + 6] == 'i' && b[i + 7] == 'f') {
                        int tiff = i + 10;
                        boolean le = b[tiff] == 'I';
                        int ifd = tiff + u32(b, tiff + 4, le);
                        int n = u16(b, ifd, le);
                        for (int k = 0; k < n; k++) {
                            int e = ifd + 2 + k * 12;
                            if (u16(b, e, le) == 0x0112) return u16(b, e + 8, le);
                        }
                        return 1;
                    }
                    i += 2 + len;
                }
            } catch (RuntimeException ignored) {
                // malformed EXIF: keep the photo as it is
            }
            return 1;
        }

        private static int u16(byte[] b, int i, boolean le) {
            return le ? (b[i] & 255) | (b[i + 1] & 255) << 8 : (b[i] & 255) << 8 | (b[i + 1] & 255);
        }

        private static int u32(byte[] b, int i, boolean le) {
            return le ? u16(b, i, true) | u16(b, i + 2, true) << 16 : u16(b, i, false) << 16 | u16(b, i + 2, false);
        }
    }
}
