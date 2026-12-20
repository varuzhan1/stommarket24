package com.stommarket24;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stommarket24.domain.CustomerOrder;
import com.stommarket24.repo.OrderRepository;
import com.stommarket24.repo.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Clinic name / address: optional in the profile, required per order, defaulted from the profile, never written back. */
@SpringBootTest
@ActiveProfiles("autotest")
@AutoConfigureMockMvc
class ClinicDetailsTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired ProductRepository products;
    @Autowired OrderRepository orders;

    private MockHttpSession register(String extra) throws Exception {
        String body = """
                {"email":"%s@test.am","password":"secret123","name":"Doc","phone":"%s"%s}""".formatted(UUID.randomUUID(), TestPhones.unique(), extra);
        return (MockHttpSession) mvc.perform(post("/api/v1/account/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getRequest().getSession(false);
    }

    private JsonNode me(MockHttpSession s) throws Exception {
        return json.readTree(mvc.perform(get("/api/v1/account/me").session(s)).andReturn().getResponse().getContentAsString());
    }

    private ResultActions order(MockHttpSession s, String clinicFields) throws Exception {
        long id = products.findBySlug("optibond-fl").orElseThrow().getId();
        String body = """
                {"name":"Doc","phone":"+374 99 000000","country":"AM","city":"Ереван"%s,"items":[{"id":%d,"qty":1}]}""".formatted(clinicFields, id);
        var b = post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON).content(body);
        return mvc.perform(s == null ? b : b.session(s));
    }

    private CustomerOrder saved(ResultActions r) throws Exception {
        String number = json.readTree(r.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("number").asText();
        return orders.findByNumber(number).orElseThrow();
    }

    @Test
    void optionalInProfileAndRegistration() throws Exception {
        MockHttpSession plain = register("");
        assertTrue(me(plain).get("clinic_name").isNull());
        MockHttpSession owner = register(",\"account_type\":\"CLINIC_OWNER\"");          // owner without a clinic name is fine too
        assertEquals(0, me(owner).get("clinics").size());

        MockHttpSession s = register(",\"clinic_name\":\"Smile\",\"clinic_address\":\"Абовяна 1\"");
        assertEquals("Smile", me(s).get("clinic_name").asText());
        mvc.perform(patch("/api/v1/account/me").session(s).contentType(MediaType.APPLICATION_JSON)
                .content("{\"clinic_name\":\"Smile Plus\"}")).andExpect(jsonPath("$.clinic_name").value("Smile Plus"))
                .andExpect(jsonPath("$.clinic_address").value("Абовяна 1"));
        mvc.perform(patch("/api/v1/account/me").session(s).contentType(MediaType.APPLICATION_JSON)
                .content("{\"clinic_address\":\"\"}")).andExpect(jsonPath("$.clinic_address").isEmpty());
    }

    @Test
    void orderTakesProfileDefaultsAndOwnValuesStayInTheOrder() throws Exception {
        MockHttpSession s = register(",\"clinic_name\":\"Smile\",\"clinic_address\":\"Абовяна 1\"");
        TestPhones.verify(mvc, json, s);

        // nothing sent -> backend fills both from the profile
        CustomerOrder a = saved(order(s, ""));
        assertEquals("Smile", a.getClinic());
        assertEquals("Абовяна 1", a.getAddress());

        // changed for this order only
        CustomerOrder b = saved(order(s, ",\"clinic\":\"Филиал\",\"address\":\"Комитаса 5\""));
        assertEquals("Филиал", b.getClinic());
        assertEquals("Комитаса 5", b.getAddress());
        JsonNode profile = me(s);
        assertEquals("Smile", profile.get("clinic_name").asText());
        assertEquals("Абовяна 1", profile.get("clinic_address").asText());
        // the first order is untouched too
        assertEquals("Smile", orders.findByNumber(a.getNumber()).orElseThrow().getClinic());
    }

    @Test
    void requiredAtCheckoutWhenTheProfileHasNothing() throws Exception {
        MockHttpSession s = register("");
        TestPhones.verify(mvc, json, s);
        order(s, "").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.clinic").value("required"))
                .andExpect(jsonPath("$.fields.address").value("required"));
        order(s, ",\"clinic\":\"   \",\"address\":\"Абовяна 1\"").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.clinic").value("required"));
        saved(order(s, ",\"clinic\":\"Smile\",\"address\":\"Абовяна 1\""));
        assertTrue(me(s).get("clinic_name").isNull());   // typed at checkout -> not copied into the profile
        // guest: same rule
        order(null, ",\"address\":\"ул. 1\"").andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields.clinic").value("required"));
    }
}
