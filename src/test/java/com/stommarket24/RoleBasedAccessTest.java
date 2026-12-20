package com.stommarket24;

import com.stommarket24.domain.Role;
import com.stommarket24.repo.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** One sign-in for everybody; the admin panel follows the ADMIN role, checked against the database on every request. */
@SpringBootTest
@ActiveProfiles("autotest")
@AutoConfigureMockMvc
class RoleBasedAccessTest {
    @Autowired MockMvc mvc;
    @Autowired AppUserRepository users;
    @Autowired TransactionTemplate tx;

    private MockHttpSession login(String login, String password) throws Exception {
        return (MockHttpSession) mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(login, password)))
                .andExpect(status().isOk()).andReturn().getRequest().getSession(false);
    }

    private String registerCustomer() throws Exception {
        String mail = UUID.randomUUID() + "@test.am";
        mvc.perform(post("/api/v1/account/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"email":"%s","password":"secret123","name":"Doc","phone":"%s"}""".formatted(mail, TestPhones.unique())))
                .andExpect(status().isCreated());
        return mail;
    }

    private void setAdmin(String mail, boolean on) {
        tx.executeWithoutResult(s -> {
            var u = users.findByEmailIgnoreCase(mail).orElseThrow();
            if (on) u.grantRole(Role.ADMIN); else u.revokeRole(Role.ADMIN);
        });
    }

    @Test
    void adminUsesTheCommonSignInAndGetsBothInterfaces() throws Exception {
        MockHttpSession s = (MockHttpSession) mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@stommarket24.local\",\"password\":\"admin12345\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles", hasItem("ADMIN"))).andExpect(jsonPath("$.roles", hasItem("USER")))
                .andReturn().getRequest().getSession(false);
        // Admin panel
        mvc.perform(get("/admin/").session(s)).andExpect(forwardedUrl("/admin/index.html"));
        mvc.perform(get("/admin/login").session(s)).andExpect(redirectedUrl("/admin/"));
        mvc.perform(get("/api/v1/admin/stats").session(s)).andExpect(status().isOk());
        // ...and the store's own account area with the same session
        mvc.perform(get("/api/v1/account/me").session(s)).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("admin@stommarket24.local"));
        // The shop can't lose its admin by a click on "delete account"
        mvc.perform(post("/api/v1/account/delete").session(s).contentType(MediaType.APPLICATION_JSON)
                .content("{\"password\":\"admin12345\"}")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("admin_account"));
    }

    @Test
    void guestsAndCustomersDontReachThePanel() throws Exception {
        mvc.perform(get("/admin/")).andExpect(redirectedUrl("/account.html?next=/admin/"));
        mvc.perform(get("/admin/login")).andExpect(redirectedUrl("/account.html?next=/admin/"));
        mvc.perform(get("/admin/index.html")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/admin/stats")).andExpect(status().isUnauthorized());

        String mail = registerCustomer();
        // An old client asking for the "admin scope" gets nothing extra.
        MockHttpSession s = (MockHttpSession) mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\",\"password\":\"secret123\",\"scope\":\"admin\"}".formatted(mail)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.roles", not(hasItem("ADMIN"))))
                .andReturn().getRequest().getSession(false);
        mvc.perform(get("/admin/").session(s)).andExpect(redirectedUrl("/"));
        mvc.perform(get("/admin/index.html").session(s)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/admin/stats").session(s)).andExpect(status().isForbidden());
        mvc.perform(put("/api/v1/admin/settings").session(s).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/account/me").session(s)).andExpect(status().isOk());
    }

    @Test
    void grantingAndRevokingTheRoleIsEnforcedAtOnce() throws Exception {
        String mail = registerCustomer();
        setAdmin(mail, true);
        MockHttpSession s = login(mail, "secret123");
        mvc.perform(get("/api/v1/admin/stats").session(s)).andExpect(status().isOk());

        setAdmin(mail, false);   // the session still says ROLE_ADMIN, the database no longer does
        mvc.perform(get("/api/v1/admin/stats").session(s)).andExpect(status().isForbidden());
        mvc.perform(get("/admin/").session(s)).andExpect(redirectedUrl("/"));
        mvc.perform(get("/api/v1/auth/me").session(s)).andExpect(jsonPath("$.roles", not(hasItem("ADMIN"))));
        mvc.perform(get("/api/v1/account/me").session(s)).andExpect(status().isOk());

        // A role granted later needs a fresh sign-in (the session's roles are fixed at sign-in).
        setAdmin(mail, true);
        mvc.perform(get("/api/v1/admin/stats").session(login(mail, "secret123"))).andExpect(status().isOk());
    }
}
