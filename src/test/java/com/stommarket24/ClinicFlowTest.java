package com.stommarket24;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stommarket24.domain.AppUser;
import com.stommarket24.domain.Product;
import com.stommarket24.repo.AppUserRepository;
import com.stommarket24.repo.ProductRepository;
import com.stommarket24.service.GroupCartService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("autotest")
@AutoConfigureMockMvc
class ClinicFlowTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired ProductRepository products;
    @Autowired AppUserRepository users;
    @Autowired GroupCartService carts;

    private static final String DELIVERY = """
            {"name":"Клиника","phone":"+374 99 111111","country":"AM","city":"Ереван","address":"ул. 2"}""";

    private MockHttpSession register(String type, String clinic) throws Exception {
        String email = UUID.randomUUID() + "@test.am";
        String body = """
                {"email":"%s","password":"secret123","name":"User","phone":"%s","account_type":"%s"%s}"""
                .formatted(email, TestPhones.unique(), type, clinic == null ? "" : ",\"clinic_name\":\"" + clinic + "\"");
        return (MockHttpSession) mvc.perform(post("/api/v1/account/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getRequest().getSession(false);
    }

    private JsonNode get(MockHttpSession s, String url) throws Exception {
        return json.readTree(mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(url).session(s))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
    }

    @Test
    void ownerInvitesDoctorDoctorAddsOnlyOwnerOrders() throws Exception {
        MockHttpSession owner = register("CLINIC_OWNER", "Smile Clinic");
        long clinicId = get(owner, "/api/v1/account/me").get("clinics").get(0).get("id").asLong();
        Product p = products.findBySlug("harmonize").orElseThrow();
        p.setStockQty(100);
        products.save(p);

        // owner finds a registered user and invites them; the invitation arrives as a notification
        MockHttpSession doctor = register("CUSTOMER", null);
        MockHttpSession outsider = register("CUSTOMER", null);
        JsonNode doctorMe = get(doctor, "/api/v1/account/me");
        JsonNode found = get(owner, "/api/v1/clinics/" + clinicId + "/user-search?q=" + doctorMe.get("email").asText());
        assertEquals(doctorMe.get("id").asLong(), found.get(0).get("id").asLong());
        mvc.perform(post("/api/v1/clinics/" + clinicId + "/invitations").session(owner).contentType(MediaType.APPLICATION_JSON)
                .content("{\"user_id\":" + doctorMe.get("id").asLong() + "}")).andExpect(status().isCreated());
        JsonNode note = get(doctor, "/api/v1/account/notifications");
        assertEquals(1, note.get("unread").asInt());
        assertEquals("CLINIC_INVITATION", note.get("items").get(0).get("type").asText());
        long invId = note.get("items").get(0).get("invitation").get("id").asLong();
        mvc.perform(post("/api/v1/account/invitations/" + invId + "/accept").session(outsider)).andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/account/invitations/" + invId + "/accept").session(doctor))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ACCEPTED"));
        mvc.perform(post("/api/v1/account/invitations/" + invId + "/accept").session(doctor)).andExpect(status().isConflict());
        assertEquals("DOCTOR", get(doctor, "/api/v1/account/me").get("clinics").get(0).get("role").asText());
        assertEquals("INVITATION_ACCEPTED", get(owner, "/api/v1/account/notifications").get("items").get(0).get("type").asText());

        // doctor adds, can't order or invite
        mvc.perform(post("/api/v1/clinics/" + clinicId + "/cart/items").session(doctor).contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":" + p.getId() + ",\"qty\":3}")).andExpect(status().isCreated());
        mvc.perform(post("/api/v1/clinics/" + clinicId + "/cart/checkout").session(doctor).contentType(MediaType.APPLICATION_JSON)
                .content(DELIVERY)).andExpect(status().isForbidden()).andExpect(jsonPath("$.error").value("only_owner"));
        mvc.perform(post("/api/v1/clinics/" + clinicId + "/invitations").session(doctor).contentType(MediaType.APPLICATION_JSON)
                .content("{\"user_id\":" + get(outsider, "/api/v1/account/me").get("id").asLong() + "}")).andExpect(status().isForbidden());

        // outsiders and guests see nothing
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/v1/clinics/" + clinicId + "/cart")
                .session(outsider)).andExpect(status().isForbidden());
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/v1/clinics/" + clinicId + "/cart"))
                .andExpect(status().isUnauthorized());

        // owner sees the doctor's line; the first order needs a confirmed phone (NEW -> VERIFIED)
        JsonNode cart = get(owner, "/api/v1/clinics/" + clinicId + "/cart");
        assertEquals(3, cart.get("items").get(0).get("qty").asInt());
        assertEquals(true, cart.get("can_checkout").asBoolean());
        mvc.perform(post("/api/v1/clinics/" + clinicId + "/cart/checkout").session(owner).contentType(MediaType.APPLICATION_JSON)
                .content(DELIVERY)).andExpect(status().isForbidden()).andExpect(jsonPath("$.error").value("phone_verification_required"));
        TestPhones.verify(mvc, json, owner);
        mvc.perform(post("/api/v1/clinics/" + clinicId + "/cart/checkout").session(owner).contentType(MediaType.APPLICATION_JSON)
                .content(DELIVERY)).andExpect(status().isCreated()).andExpect(jsonPath("$.number").exists());
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/v1/clinics/" + clinicId + "/cart").session(doctor))
                .andExpect(jsonPath("$.items", hasSize(0)));
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/v1/account/orders").session(owner))
                .andExpect(jsonPath("$", hasSize(1)));
        assertEquals(97, products.currentStock(p.getId()));
    }

    @Test
    void customerCannotCreateClinicAndAdminIsNotACustomer() throws Exception {
        MockHttpSession customer = register("CUSTOMER", null);
        mvc.perform(post("/api/v1/clinics").session(customer).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"X\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/account/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"admin@stommarket24.local\",\"password\":\"secret123\",\"name\":\"x\",\"phone\":\"" + TestPhones.unique() + "\"}")).andExpect(status().isConflict());
        mvc.perform(post("/api/v1/account/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"bad\",\"password\":\"1\",\"name\":\"\"}")).andExpect(status().isBadRequest());
    }

    @Test
    void parallelAddsToTheSharedCartAreNotLost() throws Exception {
        MockHttpSession owner = register("CLINIC_OWNER", "Parallel Clinic");
        JsonNode me = get(owner, "/api/v1/account/me");
        long clinicId = me.get("clinics").get(0).get("id").asLong();
        AppUser ownerUser = users.findById(me.get("id").asLong()).orElseThrow();
        long productId = products.findBySlug("optibond-fl").orElseThrow().getId();

        ExecutorService pool = Executors.newFixedThreadPool(12);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<?>> fs = new ArrayList<>();
        for (int i = 0; i < 12; i++) fs.add(pool.submit(() -> { go.await(); carts.add(ownerUser, clinicId, productId, 1); return null; }));
        go.countDown();
        for (Future<?> f : fs) f.get(60, TimeUnit.SECONDS);
        pool.shutdown();

        JsonNode cart = get(owner, "/api/v1/clinics/" + clinicId + "/cart");
        assertEquals(1, cart.get("items").size());
        assertEquals(12, cart.get("items").get(0).get("qty").asInt());
    }
}
