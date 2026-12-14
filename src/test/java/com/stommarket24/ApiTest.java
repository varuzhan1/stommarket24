package com.stommarket24;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class ApiTest {
    @Autowired MockMvc mvc;

    @Test
    void catalogIsSeededAndFiltered() throws Exception {
        mvc.perform(get("/api/v1/products")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(11)));
        mvc.perform(get("/api/v1/products").param("category", "whitening")).andExpect(jsonPath("$", hasSize(3)));
        mvc.perform(get("/api/v1/products").param("q", "optibond")).andExpect(jsonPath("$[0].slug").value("optibond-fl"));
        mvc.perform(get("/api/v1/products/ah-plus"))
                .andExpect(jsonPath("$.product.is_featured").value(true))
                .andExpect(jsonPath("$.product.specs", hasSize(3)));
        mvc.perform(get("/api/v1/meta")).andExpect(jsonPath("$.payment_methods[0].id").value("cash"));
    }

    @Test
    void cashOrderUsesServerPricesAndCanBeTracked() throws Exception {
        String body = """
                {"name":"Тест","phone":"+374 99 000000","country":"AM","city":"Ереван","address":"ул. 1","clinic":"Smile",
                 "payment_method":"cash","items":[{"id":1,"qty":2}]}""";
        String res = mvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.has_price_requests").value(true))
                .andExpect(jsonPath("$.number", startsWith("SM")))
                .andReturn().getResponse().getContentAsString();
        String number = res.replaceAll(".*\"number\":\"([^\"]+)\".*", "$1");
        mvc.perform(get("/api/v1/orders/" + number).param("phone", "37499000000"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("NEW"));
        mvc.perform(get("/api/v1/orders/" + number).param("phone", "111")).andExpect(status().isNotFound());
    }

    @Test
    void invalidOrderIsRejected() throws Exception {
        mvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"payment_method\":\"card\",\"items\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.paymentMethod").value("unsupported"))
                .andExpect(jsonPath("$.fields.items").value("empty"));
    }

    @Test
    void adminRequiresLogin() throws Exception {
        mvc.perform(get("/api/v1/admin/orders")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/auth/me")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"admin@stommarket24.local\",\"password\":\"wrong\"}")).andExpect(status().isUnauthorized());

        MockHttpSession session = (MockHttpSession) mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@stommarket24.local\",\"password\":\"admin12345\",\"scope\":\"admin\"}"))
                .andExpect(status().isOk()).andReturn().getRequest().getSession(false);
        mvc.perform(get("/api/v1/admin/stats").session(session)).andExpect(status().isOk()).andExpect(jsonPath("$.products").value(11));
        mvc.perform(put("/api/v1/admin/products/1").session(session).contentType(MediaType.APPLICATION_JSON)
                .content("{\"price\":\"15000\"}")).andExpect(jsonPath("$.price").value(15000));
    }
}
