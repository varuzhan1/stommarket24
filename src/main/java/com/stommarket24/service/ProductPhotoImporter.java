package com.stommarket24.service;

import com.stommarket24.domain.Product;
import com.stommarket24.repo.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Gives every starter product a clean photo on startup, with no manual steps.
 *
 * <p>1. Official manufacturer pack shots (several mirrors per product, first that works wins),
 * normalised to a 1200×1200 white square with the product centred.
 * <br>2. Otherwise the cover of the product's Instagram <b>photo</b> post, cropped to a square.
 * Reels are never used: their covers are video frames with a play button.
 *
 * <p>Photos uploaded in the admin panel are never replaced.
 */
@Service
public class ProductPhotoImporter {
    private static final Logger log = LoggerFactory.getLogger(ProductPhotoImporter.class);
    private static final int SIZE = 1200;
    private static final String VERSION = "-v2";
    private static final String BROWSER_UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0 Safari/537.36";
    private static final String IG_UA = "facebookexternalhit/1.1 (+http://www.facebook.com/externalhit_uatext.php)";
    private static final Pattern OG = Pattern.compile("<meta[^>]+property=\"og:image\"[^>]+content=\"([^\"]+)\"|content=\"([^\"]+)\"[^>]+property=\"og:image\"");

    /** Official pack shots of the starter catalog (manufacturer images published by distributors). */
    static final Map<String, List<String>> PACKSHOTS = Map.ofEntries(
            Map.entry("optibond-fl", List.of(
                    "https://store.kerrdental.com/en-uk/media/catalog/product/cache/17f7493cc4ee3643104145b2529aa26e/3/5/35369_optibond_fl_bottle_kit.png",
                    "https://static.ticimax.cloud/45474/uploads/urunresimleri/buyuk/kerr-optibond-fl-kit-4-6-4554.jpg")),
            Map.entry("optishade", List.of(
                    "https://uqm-shop.ru/upload/iblock/aad/aad9561102756950c339ed2d06e86061.jpg")),
            Map.entry("harmonize", List.of(
                    "https://stardentalsupplies.com/wp-content/uploads/2023/10/Harmonize-Kerr-1.jpg",
                    "https://dentosmed.cl/wp-content/uploads/2026/04/HARMONIZE-TRIAL-KIT-4-JERINGAS-1-300x300.jpg")),
            Map.entry("modeling-resin", List.of(
                    "https://ir.ozone.ru/s3/multimedia-n/c1000/6799767395.jpg")),
            Map.entry("ah-plus", List.of(
                    "https://www.dental-leader.it/Images/ProdottiZoom/12-992.jpg",
                    "https://5.imimg.com/data5/ECOM/Default/2023/2/FY/ZZ/VO/135351955/dentsply-ah-plus-root-canal-sealant-1000x1000.jpg",
                    "https://protexx.ca/wp-content/uploads/2023/11/AH_PLUS_SILVER_FREE_1024x1024.jpg")),
            Map.entry("estelite-color", List.of(
                    "https://dentstore.ro/58715-zoom_default/estelite-color-kit-13-seringi-tokuyama.jpg",
                    "https://omega.tokuyama-us.com/wp-content/uploads/2020/10/estelite-color-kit.jpg")),
            Map.entry("speedex-kit", List.of(
                    "https://5.imimg.com/data5/SELLER/Default/2021/5/EQ/UW/ZA/10928854/colsc-speedex-chico-1000x1000.png",
                    "https://5.imimg.com/data5/SELLER/Default/2023/12/364947294/BF/CI/KO/4636376/coltene-speedex-putty-set-c-silicon-impression-material-500x500.jpg")),
            Map.entry("philips-zoom-whitening-kit", List.of(
                    "https://www.sadental.com.sg/wp-content/uploads/2022/08/Philips-zoom-chairside-whitening-kit-25_.jpg",
                    "https://galladental.com.my/wp-content/uploads/2023/06/zoom-chairside-kit.jpg")),
            Map.entry("philips-zoom-4-whitespeed", List.of(
                    "https://www.sadental.com.sg/wp-content/uploads/2021/08/Philips-ZOOM-WhiteSpeed-LED-Accelerator.jpg",
                    "https://images.philips.com/is/image/philipsconsumer/7ed9d9beac8f4758a2ffac5f00c2babe?$pnglarge$&wid=1250")),
            Map.entry("philips-zoom-4-ch-double-kit", List.of(
                    "https://amfodent.ru/image/cache/product-osn/zoom_ch_double_kit_dvoynoy_nabor_dlya_otbelivaniya_s_uluchshennym_gelem_dlya_2_h_pacientov_128-650x650-1000x1000.jpg"))
    );

    private final ProductRepository products;
    private final ImageStorage storage;
    private final boolean enabled;
    private final HttpClient http = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL).connectTimeout(Duration.ofSeconds(10)).build();

    public ProductPhotoImporter(ProductRepository products, ImageStorage storage,
                                @Value("${app.product-photos.import:true}") boolean enabled) {
        this.products = products; this.storage = storage; this.enabled = enabled;
    }

    @Async
    @EventListener(ApplicationReadyEvent.class)
    public void importMissing() {
        if (!enabled) return;
        int ok = 0, fail = 0;
        for (Product p : products.findAll()) {
            if (!needsPhoto(p)) continue;
            try {
                byte[] jpg = packShot(p.getSlug());
                if (jpg == null) jpg = instagramPhoto(p.getInstagramUrl());
                if (jpg == null) { fail++; continue; }
                p.setImage(storage.save(new ByteArrayInputStream(jpg), p.getSlug() + VERSION + ".jpg"));
                products.save(p);
                ok++;
            } catch (Exception e) {
                fail++;
                log.warn("Photo for '{}' not imported: {}", p.getSlug(), e.getMessage());
            }
        }
        if (ok + fail > 0) log.info("Product photos imported: {}, not available: {}", ok, fail);
    }

    /** No photo yet, or the old automatic Instagram import (/uploads/{slug}.jpg) that may be a reel frame. */
    static boolean needsPhoto(Product p) {
        String img = p.getImage();
        return img == null || img.isBlank() || img.equals("/uploads/" + p.getSlug() + ".jpg");
    }

    private byte[] packShot(String slug) {
        for (String url : PACKSHOTS.getOrDefault(slug, List.of())) {
            try {
                BufferedImage src = ImageIO.read(new ByteArrayInputStream(download(url, BROWSER_UA)));
                if (src == null) throw new IllegalStateException("unsupported image format");
                return jpeg(onWhiteSquare(src));
            } catch (Exception e) {
                log.debug("Pack shot {} failed: {}", url, e.getMessage());
            }
        }
        return null;
    }

    private byte[] instagramPhoto(String postUrl) throws Exception {
        if (postUrl == null || !postUrl.contains("/p/")) return null; // reels: video frame with a play button
        String html = new String(download(postUrl, IG_UA));
        Matcher m = OG.matcher(html);
        if (!m.find()) return null;
        String url = (m.group(1) != null ? m.group(1) : m.group(2)).replace("&amp;", "&");
        BufferedImage src = ImageIO.read(new ByteArrayInputStream(download(url, IG_UA)));
        return src == null ? null : jpeg(squareCrop(src));
    }

    /** Trims the near-white margin, then centres the product on a white square with even padding. */
    static BufferedImage onWhiteSquare(BufferedImage src) {
        BufferedImage flat = flatten(src);
        Rectangle box = contentBox(flat);
        BufferedImage cut = flat.getSubimage(box.x, box.y, box.width, box.height);
        int inner = (int) (SIZE * 0.84);
        double k = Math.min((double) inner / cut.getWidth(), (double) inner / cut.getHeight());
        int w = (int) Math.round(cut.getWidth() * k), h = (int) Math.round(cut.getHeight() * k);
        BufferedImage out = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        quality(g);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, SIZE, SIZE);
        g.drawImage(cut, (SIZE - w) / 2, (SIZE - h) / 2, w, h, null);
        g.dispose();
        return out;
    }

    static BufferedImage squareCrop(BufferedImage src) {
        BufferedImage flat = flatten(src);
        int s = Math.min(flat.getWidth(), flat.getHeight());
        BufferedImage cut = flat.getSubimage((flat.getWidth() - s) / 2, (flat.getHeight() - s) / 2, s, s);
        BufferedImage out = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        quality(g);
        g.drawImage(cut, 0, 0, SIZE, SIZE, null);
        g.dispose();
        return out;
    }

    private static BufferedImage flatten(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, out.getWidth(), out.getHeight());
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return out;
    }

    /** Bounding box of everything that is not (almost) white. */
    private static Rectangle contentBox(BufferedImage img) {
        int minX = img.getWidth(), minY = img.getHeight(), maxX = -1, maxY = -1;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 255, gr = (rgb >> 8) & 255, b = rgb & 255;
                if (r < 240 || gr < 240 || b < 240) {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }
        if (maxX < 0) return new Rectangle(0, 0, img.getWidth(), img.getHeight());
        return new Rectangle(minX, minY, maxX - minX + 1, maxY - minY + 1);
    }

    private static void quality(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    }

    static byte[] jpeg(BufferedImage img) throws Exception {
        ImageWriter w = ImageIO.getImageWritersByFormatName("jpg").next();
        ImageWriteParam p = w.getDefaultWriteParam();
        p.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        p.setCompressionQuality(0.9f);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ImageOutputStream out = ImageIO.createImageOutputStream(bytes)) {
            w.setOutput(out);
            w.write(null, new IIOImage(img, null, null), p);
        } finally {
            w.dispose();
        }
        return bytes.toByteArray();
    }

    private byte[] download(String url, String ua) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .header("User-Agent", ua)
                .header("Accept", "image/jpeg,image/png,image/*;q=0.8,*/*;q=0.5")
                .timeout(Duration.ofSeconds(25)).build();
        HttpResponse<byte[]> r = http.send(req, HttpResponse.BodyHandlers.ofByteArray());
        if (r.statusCode() != 200) throw new IllegalStateException("HTTP " + r.statusCode());
        return r.body();
    }
}
