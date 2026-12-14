package com.stommarket24;

import com.stommarket24.repo.ProductRepository;
import com.stommarket24.service.ImageStorage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Upload → processed preview (not published) → admin accepts or rejects. */
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class ProductPhotoApprovalTest {
    private static final String SLUG = "harmonize";

    @Autowired MockMvc mvc;
    @Autowired ProductRepository products;
    @Autowired ImageStorage storage;

    private MockHttpSession admin;
    private long id;
    private String imageBefore;

    @BeforeEach
    void setUp() throws Exception {
        admin = (MockHttpSession) mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@stommarket24.local\",\"password\":\"admin12345\",\"scope\":\"admin\"}"))
                .andExpect(status().isOk()).andReturn().getRequest().getSession(false);
        var p = products.findBySlug(SLUG).orElseThrow();
        p.setImage("/uploads/current-photo.jpg");
        products.save(p);
        id = p.getId();
        imageBefore = p.getImage();
    }

    @AfterEach
    void restore() {
        var p = products.findById(id).orElseThrow();
        p.setImage(null);
        p.setImageOriginal(null);
        p.setPendingImage(null, null);
        products.save(p);
    }

    @Test
    void processedPhotoIsPublishedOnlyAfterApproval() throws Exception {
        byte[] upload = photo();
        String res = mvc.perform(multipart("/api/v1/admin/products/" + id + "/photo-draft")
                        .file(new MockMultipartFile("file", "Новое фото.png", "image/png", upload)).session(admin))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.draft.original", startsWith("/uploads/originals/")))
                .andExpect(jsonPath("$.draft.styled", allOf(startsWith("/uploads/styled/"), endsWith(".jpg"))))
                .andReturn().getResponse().getContentAsString();
        String original = res.replaceAll(".*\"original\":\"([^\"]+)\".*", "$1");
        String styled = res.replaceAll(".*\"styled\":\"([^\"]+)\".*", "$1");

        // the original is kept byte for byte, the styled copy is a 1200×1200 JPEG
        assertArrayEquals(upload, Files.readAllBytes(file(original)));
        BufferedImage s = ImageIO.read(file(styled).toFile());
        assertEquals(1200, s.getWidth());
        assertEquals(1200, s.getHeight());

        // not published yet: the shop and the product form still show the current photo
        mvc.perform(get("/api/v1/products/" + SLUG)).andExpect(jsonPath("$.product.image").value(imageBefore));
        mvc.perform(get("/api/v1/products")).andExpect(content().string(not(containsString("/uploads/styled/"))));
        mvc.perform(get("/api/v1/admin/products/" + id).session(admin)).andExpect(jsonPath("$.image").value(imageBefore));
        mvc.perform(get("/api/v1/admin/products/" + id + "/photo-draft").session(admin))
                .andExpect(jsonPath("$.draft.styled").value(styled));
        mvc.perform(get("/api/v1/admin/stats").session(admin)).andExpect(jsonPath("$.photos_pending").value(1));

        // accepted: published, the original is remembered, the draft is gone
        mvc.perform(post("/api/v1/admin/products/" + id + "/photo-draft/accept").session(admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.image").value(styled));
        mvc.perform(get("/api/v1/products/" + SLUG)).andExpect(jsonPath("$.product.image").value(styled));
        mvc.perform(get("/api/v1/admin/products/" + id + "/photo-draft").session(admin))
                .andExpect(jsonPath("$.draft").value(nullValue()));
        assertEquals(original, products.findById(id).orElseThrow().getImageOriginal());
        mvc.perform(get("/api/v1/admin/stats").session(admin)).andExpect(jsonPath("$.photos_pending").value(0));
        mvc.perform(post("/api/v1/admin/products/" + id + "/photo-draft/accept").session(admin))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectedPhotoNeverReachesTheShop() throws Exception {
        mvc.perform(multipart("/api/v1/admin/products/" + id + "/photo-draft")
                        .file(new MockMultipartFile("file", "p.png", "image/png", photo())).session(admin))
                .andExpect(status().isCreated());
        String original = products.findById(id).orElseThrow().getPendingImageOriginal();

        mvc.perform(delete("/api/v1/admin/products/" + id + "/photo-draft").session(admin)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/products/" + SLUG)).andExpect(jsonPath("$.product.image").value(imageBefore));
        mvc.perform(get("/api/v1/admin/products/" + id + "/photo-draft").session(admin))
                .andExpect(jsonPath("$.draft").value(nullValue()));
        assertTrue(Files.exists(file(original)), "the uploaded original is kept even when rejected");
    }

    @Test
    void brokenFileIsRefusedAndChangesNothing() throws Exception {
        mvc.perform(multipart("/api/v1/admin/products/" + id + "/photo-draft")
                        .file(new MockMultipartFile("file", "x.png", "image/png", "not an image".getBytes())).session(admin))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").value("image_unreadable"));
        mvc.perform(multipart("/api/v1/admin/products/" + id + "/photo-draft")
                        .file(new MockMultipartFile("file", "x.pdf", "application/pdf", photo())).session(admin))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").value("image_required"));
        var p = products.findById(id).orElseThrow();
        assertNull(p.getPendingImage());
        assertEquals(imageBefore, p.getImage());
    }

    @Test
    void onlyAdminsCanManagePhotos() throws Exception {
        mvc.perform(multipart("/api/v1/admin/products/" + id + "/photo-draft")
                        .file(new MockMultipartFile("file", "p.png", "image/png", photo())))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/admin/products/" + id + "/photo-draft/accept")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/admin/products/999999/photo-draft").session(admin)).andExpect(status().isNotFound());
    }

    private Path file(String url) {
        return storage.dir().resolve(url.substring("/uploads/".length()));
    }

    private static byte[] photo() throws Exception {
        BufferedImage img = new BufferedImage(900, 500, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE); g.fillRect(0, 0, 900, 500);
        g.setColor(new Color(19, 128, 106)); g.fillRect(100, 100, 200, 250);
        g.dispose();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, "png", out);
        return out.toByteArray();
    }
}
