package com.stommarket24;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("junit")
@AutoConfigureMockMvc
class SeoTest {
    @Autowired MockMvc mvc;

    @Test
    void robotsAndSitemap() throws Exception {
        mvc.perform(get("/robots.txt")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Sitemap: https://stommarket24.shop/sitemap.xml")))
                .andExpect(content().string(containsString("Disallow: /admin")))
                .andExpect(content().string(not(containsString("Disallow: /api/v1/products"))))
                .andExpect(header().doesNotExist("X-Robots-Tag"));
        mvc.perform(get("/sitemap.xml")).andExpect(status().isOk())
                .andExpect(content().string(containsString("<loc>https://stommarket24.shop/product.html?slug=ah-plus</loc>")))
                .andExpect(content().string(containsString("<loc>https://stommarket24.shop/product.html?slug=ah-plus&amp;lang=hy</loc>")))
                .andExpect(content().string(containsString("hreflang=\"x-default\"")))
                .andExpect(content().string(containsString("catalog.html?category=whitening")));
        mvc.perform(get("/llms.txt")).andExpect(status().isOk()).andExpect(content().string(containsString("Armenia")));
    }

    @Test
    void pagesAreServerRendered() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(containsString("<link rel=\"canonical\" href=\"https://stommarket24.shop/\">")))
                .andExpect(content().string(containsString("\"@type\":\"OnlineStore\"")))
                .andExpect(content().string(containsString("hreflang=\"hy\" href=\"https://stommarket24.shop/?lang=hy\"")))
                .andExpect(content().string(containsString("/product.html?slug=ah-plus")));
        mvc.perform(get("/product.html").param("slug", "ah-plus").param("lang", "en")).andExpect(status().isOk())
                .andExpect(content().string(containsString("<html lang=\"en\">")))
                .andExpect(content().string(containsString("\"@type\":\"Product\"")))
                .andExpect(content().string(containsString("og:title")))
                .andExpect(content().string(containsString("<script type=\"module\" src=\"/js/pages/product.js\"></script>")));
        mvc.perform(get("/product.html").param("slug", "no-such")).andExpect(status().isNotFound())
                .andExpect(content().string(containsString("noindex")));
        mvc.perform(get("/catalog.html").param("category", "whitening").param("lang", "hy")).andExpect(status().isOk())
                .andExpect(content().string(containsString("\"@type\":\"ItemList\"")));
        mvc.perform(get("/delivery.html")).andExpect(status().isOk());
    }

    @Test
    void georgianPages() throws Exception {
        mvc.perform(get("/product.html").param("slug", "ah-plus").param("lang", "ka")).andExpect(status().isOk())
                .andExpect(content().string(containsString("<html lang=\"ka\">")))
                .andExpect(content().string(containsString("og:locale\" content=\"ka_GE\"")))
                .andExpect(content().string(containsString("AH Plus — არხების სილერი")))
                .andExpect(content().string(containsString("hreflang=\"ka\" href=\"https://stommarket24.shop/product.html?slug=ah-plus&amp;lang=ka\"")));
        mvc.perform(get("/sitemap.xml")).andExpect(status().isOk())
                .andExpect(content().string(containsString("hreflang=\"ka\"")));
        mvc.perform(get("/api/v1/meta")).andExpect(status().isOk())
                .andExpect(content().string(containsString("\"name_ka\":\"გათეთრება\"")));
    }
}
