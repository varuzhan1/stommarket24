package com.stommarket24;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import java.util.concurrent.atomic.AtomicLong;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Confirms a session's phone through the real API (local SMS mode returns dev_code). */
final class TestPhones {
    private static final AtomicLong NEXT = new AtomicLong(37490000000L + (System.nanoTime() % 1_000_000));

    static String unique() { return "+" + NEXT.incrementAndGet(); }

    static String verify(MockMvc mvc, ObjectMapper json, MockHttpSession s) throws Exception {
        String phone = unique();
        String code = json.readTree(mvc.perform(post("/api/v1/account/phone/send").session(s).contentType(MediaType.APPLICATION_JSON)
                .content("{\"phone\":\"" + phone + "\"}")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString())
                .get("dev_code").asText();
        mvc.perform(post("/api/v1/account/phone/verify").session(s).contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"" + code + "\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("VERIFIED"));
        return phone;
    }

    private TestPhones() {}
}
