package com.stommarket24.service;

import com.stommarket24.domain.Product;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;

import static org.junit.jupiter.api.Assertions.*;

class ProductPhotoImporterTest {

    @Test
    void packShotBecomesCentredWhiteSquare() throws Exception {
        BufferedImage wide = new BufferedImage(800, 300, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = wide.createGraphics();
        g.setColor(Color.WHITE); g.fillRect(0, 0, 800, 300);
        g.setColor(Color.BLUE); g.fillRect(100, 100, 200, 100); // product off-centre
        g.dispose();

        BufferedImage out = ImageIO.read(new ByteArrayInputStream(
                ProductPhotoImporter.jpeg(ProductPhotoImporter.onWhiteSquare(wide))));
        assertEquals(1200, out.getWidth());
        assertEquals(1200, out.getHeight());
        assertTrue(isWhite(out.getRGB(5, 5)), "corner stays white");
        int c = out.getRGB(600, 600);
        assertTrue((c & 255) > 200 && ((c >> 16) & 255) < 60, "product is centred");
    }

    @Test
    void replacesOnlyAutomaticImports() {
        Product p = new Product();
        p.setSlug("optibond-fl");
        assertTrue(ProductPhotoImporter.needsPhoto(p));
        p.setImage("/uploads/optibond-fl.jpg");          // old Instagram import (reel frame)
        assertTrue(ProductPhotoImporter.needsPhoto(p));
        p.setImage("/uploads/optibond-fl-v2.jpg");       // already replaced
        assertFalse(ProductPhotoImporter.needsPhoto(p));
        p.setImage("/uploads/m1abc-my-photo.jpg");       // uploaded in the admin panel
        assertFalse(ProductPhotoImporter.needsPhoto(p));
    }

    private static boolean isWhite(int rgb) {
        return ((rgb >> 16) & 255) > 245 && ((rgb >> 8) & 255) > 245 && (rgb & 255) > 245;
    }
}
