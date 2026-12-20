package com.stommarket24;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.PropertiesLoaderUtils;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** The local / prod profiles: each sets everything that differs, and the local copy stays out of search engines. */
@SpringBootTest(properties = "app.seo.indexing=false")
@ActiveProfiles("junit")
@AutoConfigureMockMvc
class EnvironmentsTest {
    @Autowired MockMvc mvc;

    private static final List<String> PER_ENVIRONMENT = List.of("app.env", "app.db.embedded", "spring.datasource.url",
            "spring.datasource.username", "spring.datasource.password", "app.admin.email", "app.admin.password",
            "app.uploads-dir", "app.product-photos.import", "app.sms.provider", "app.cors.allowed-origins",
            "app.site-url", "app.seo.indexing");

    private static Properties load(String file) throws Exception {
        return PropertiesLoaderUtils.loadProperties(new ClassPathResource(file));
    }

    @Test
    void everyEnvironmentSetsItsOwnValues() throws Exception {
        Properties common = load("application.properties");
        assertThat(common.getProperty("spring.profiles.default")).isEqualTo("local");
        for (String env : List.of("local", "prod")) {
            Properties p = load("application-" + env + ".properties");
            assertThat(p.getProperty("app.env")).isEqualTo(env);
            for (String key : PER_ENVIRONMENT) {
                assertThat(p).as(env + ": " + key).containsKey(key);
                assertThat(common).as("shared file must not set " + key).doesNotContainKey(key);
            }
        }
        Properties prod = load("application-prod.properties");
        assertThat(prod.getProperty("app.seo.indexing")).isEqualTo("true");
        assertThat(prod.getProperty("spring.datasource.password")).isEqualTo("${DB_PASSWORD}");
        assertThat(prod.getProperty("app.admin.password")).isEqualTo("${ADMIN_PASSWORD}");
        assertThat(load("application-local.properties").getProperty("app.db.embedded")).contains("true");
        assertThat(load("application-local.properties").getProperty("app.seo.indexing")).isEqualTo("false");
        // No paid test server: only local and prod exist (CLAUDE.md, "Окружения").
        assertThat(new ClassPathResource("application-test.properties").exists()).isFalse();
    }

    @Test
    void nonProductionCopyIsNotIndexed() throws Exception {
        mvc.perform(get("/robots.txt")).andExpect(status().isOk())
                .andExpect(header().string("X-Robots-Tag", "noindex, nofollow"))
                .andExpect(content().string("User-agent: *\nDisallow: /\n"));
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(header().string("X-Robots-Tag", containsString("noindex")));
    }
}
