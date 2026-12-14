package com.stommarket24;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** The "coming soon" banner is on by default and the admin can switch it off and on; /meta follows at once. */
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class SoonNoticeTest {
    @Autowired MockMvc mvc;

    @Test
    void adminTogglesBanner() throws Exception {
        mvc.perform(get("/api/v1/meta")).andExpect(jsonPath("$.soon_notice").value(true));
        mvc.perform(put("/api/v1/admin/settings").contentType(MediaType.APPLICATION_JSON).content("{\"soon_notice\":false}"))
                .andExpect(status().isUnauthorized());

        MockHttpSession admin = (MockHttpSession) mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@stommarket24.local\",\"password\":\"admin12345\",\"scope\":\"admin\"}"))
                .andExpect(status().isOk()).andReturn().getRequest().getSession();
        try {
            mvc.perform(put("/api/v1/admin/settings").session(admin).contentType(MediaType.APPLICATION_JSON).content("{\"soon_notice\":false}"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.soon_notice").value(false));
            mvc.perform(get("/api/v1/meta")).andExpect(jsonPath("$.soon_notice").value(false));
        } finally {
            mvc.perform(put("/api/v1/admin/settings").session(admin).contentType(MediaType.APPLICATION_JSON).content("{\"soon_notice\":true}"))
                    .andExpect(jsonPath("$.soon_notice").value(true));
        }
        mvc.perform(get("/api/v1/meta")).andExpect(jsonPath("$.soon_notice").value(true));
    }
}
