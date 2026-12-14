package com.stommarket24;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** The admin panel has its own sign-in page, and the store's sign-in does not let admins in (and the other way round). */
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class AdminSeparationTest {
    @Autowired MockMvc mvc;

    private static final String ADMIN = "{\"email\":\"admin@stommarket24.local\",\"password\":\"admin12345\"%s}";

    @Test
    void panelOpensOnlyAfterAdminSignIn() throws Exception {
        mvc.perform(get("/admin/")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/admin/login"));
        mvc.perform(get("/admin")).andExpect(redirectedUrl("/admin/login"));
        mvc.perform(get("/admin/login")).andExpect(status().isOk()).andExpect(forwardedUrl("/admin/login.html"));

        MockHttpSession s = (MockHttpSession) mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(ADMIN.formatted(",\"scope\":\"admin\""))).andExpect(status().isOk())
                .andExpect(jsonPath("$.roles[0]").value("ADMIN")).andReturn().getRequest().getSession(false);
        mvc.perform(get("/admin/").session(s)).andExpect(forwardedUrl("/admin/index.html"));
        mvc.perform(get("/admin/login").session(s)).andExpect(redirectedUrl("/admin/"));
    }

    @Test
    void storeSignInRefusesAdminAndAdminPageRefusesCustomers() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(ADMIN.formatted("")))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.error").value("admin_account"))
                .andExpect(request().sessionAttributeDoesNotExist("SPRING_SECURITY_CONTEXT"));

        String mail = UUID.randomUUID() + "@test.am";
        mvc.perform(post("/api/v1/account/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"email":"%s","password":"secret123","name":"Doc","phone":"%s"}""".formatted(mail, TestPhones.unique())))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + mail + "\",\"password\":\"secret123\",\"scope\":\"admin\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + mail + "\",\"password\":\"secret123\"}")).andExpect(status().isOk());
    }
}
