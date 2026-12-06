package com.stommarket24.service;

import com.stommarket24.web.ApiException;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class ProductPhotoStylerTest {
    private final ProductPhotoStyler styler = new ProductPhotoStyler();

    @Test
    void packShotOnGreyishBackgroundBecomesCentredWhiteSquare() throws Exception {
        BufferedImage img = new BufferedImage(1000, 600, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(238, 238, 236)); g.fillRect(0, 0, 1000, 600); // slightly grey "white" backdrop
        g.setColor(new Color(20, 110, 90)); g.fillRect(80, 100, 240, 300);  // product, off-centre
        g.dispose();

        BufferedImage out = read(styler.style(png(img)));
        assertEquals(1200, out.getWidth());
        assertEquals(1200, out.getHeight());
        assertTrue(white(out.getRGB(10, 10)), "background becomes clean white");
        assertTrue(white(out.getRGB(1190, 1190)));
        int c = out.getRGB(600, 600);
        assertTrue(((c >> 8) & 255) > ((c >> 16) & 255) + 40, "product is centred");
        // the product fills the frame like the other catalogue photos (84% of the side)
        assertFalse(white(out.getRGB(600, 110)), "product reaches the top margin");
        assertTrue(white(out.getRGB(600, 80)), "even white margin");
    }

    @Test
    void phoneShotOnGreyTableGetsWhiteBackground() throws Exception {
        BufferedImage img = new BufferedImage(1600, 1100, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        for (int y = 0; y < 1100; y++) {                                   // grey backdrop with a gradient, warm cast
            int v = 205 + y * 20 / 1100;
            g.setColor(new Color(v + 4, v, v - 6)); g.drawLine(0, y, 1599, y);
        }
        g.setColor(new Color(20, 95, 160)); g.fillRect(360, 260, 340, 590);  // product box
        g.dispose();

        BufferedImage out = read(styler.style(png(img)));
        assertEquals(1200, out.getWidth());
        assertTrue(white(out.getRGB(10, 10)), "grey top becomes white");
        assertTrue(white(out.getRGB(1190, 1190)), "lighter bottom becomes white");
        int c = out.getRGB(600, 600);
        assertTrue((c & 255) > 120 && ((c >> 16) & 255) < 80, "product colour kept, centred");
    }

    @Test
    void transparentPngGetsWhiteBackground() throws Exception {
        BufferedImage img = new BufferedImage(400, 400, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.RED); g.fillOval(150, 150, 100, 100);
        g.dispose();
        BufferedImage out = read(styler.style(png(img)));
        assertTrue(white(out.getRGB(5, 5)), "transparency is white, not black");
        int c = out.getRGB(600, 600);
        assertTrue(((c >> 16) & 255) > 200 && ((c >> 8) & 255) < 80, "product kept and centred");
    }

    @Test
    void photoWithBusyBackgroundIsCroppedToSquareNotTrimmed() throws Exception {
        BufferedImage img = new BufferedImage(1600, 900, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(90, 70, 50)); g.fillRect(0, 0, 1600, 900);       // wooden table
        g.setColor(new Color(230, 230, 250)); g.fillRect(700, 300, 200, 300); // product in the middle
        g.dispose();
        assertNull(ProductPhotoStyler.plainBackground(img));
        BufferedImage out = read(styler.style(png(img)));
        assertEquals(1200, out.getWidth());
        assertEquals(1200, out.getHeight());
        assertFalse(white(out.getRGB(5, 5)), "scene background is kept, not replaced");
    }

    @Test
    void hugeImagesAreSubsampledWhileDecoding() throws Exception {
        BufferedImage big = new BufferedImage(5000, 3000, BufferedImage.TYPE_BYTE_GRAY);
        BufferedImage decoded = ProductPhotoStyler.decode(png(big));
        assertTrue(Math.max(decoded.getWidth(), decoded.getHeight()) <= ProductPhotoStyler.MAX_DECODE);
    }

    @Test
    void phonePhotoIsTurnedUpright() {
        BufferedImage img = new BufferedImage(300, 100, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE); g.fillRect(0, 0, 300, 100);
        g.setColor(Color.BLACK); g.fillRect(0, 0, 10, 10); // marker top-left
        g.dispose();
        BufferedImage r = ProductPhotoStyler.upright(img, 6);  // "rotate 90° clockwise"
        assertEquals(100, r.getWidth());
        assertEquals(300, r.getHeight());
        assertEquals(0, r.getRGB(95, 5) & 0xFFFFFF, "top-left corner moved to top-right");
        assertSame(img, ProductPhotoStyler.upright(img, 1));
    }

    @Test
    void readsExifOrientation() {
        // SOI, APP1 "Exif\0\0", big-endian TIFF with one IFD entry: 0x0112 = 6
        byte[] jpeg = {
                (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE1, 0, 34, 'E', 'x', 'i', 'f', 0, 0,
                'M', 'M', 0, 42, 0, 0, 0, 8,
                0, 1, 0x01, 0x12, 0, 3, 0, 0, 0, 1, 0, 6, 0, 0, 0, 0, 0, 0, 0, 0,
                (byte) 0xFF, (byte) 0xDA};
        assertEquals(6, ProductPhotoStyler.ExifOrientation.read(jpeg));
        assertEquals(1, ProductPhotoStyler.ExifOrientation.read(new byte[]{1, 2, 3}));
    }

    @Test
    void notAnImageIsRejected() {
        ApiException e = assertThrows(ApiException.class, () -> styler.style("hello".getBytes()));
        assertEquals("image_unreadable", e.getMessage());
    }

    static byte[] png(BufferedImage img) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, "png", out);
        return out.toByteArray();
    }

    private static BufferedImage read(byte[] jpg) throws Exception {
        return ImageIO.read(new ByteArrayInputStream(jpg));
    }

    private static boolean white(int rgb) {
        return ((rgb >> 16) & 255) > 245 && ((rgb >> 8) & 255) > 245 && (rgb & 255) > 245;
    }
}
