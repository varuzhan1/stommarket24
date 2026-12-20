package com.stommarket24;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stommarket24.domain.AppUser;
import com.stommarket24.repo.AppUserRepository;
import com.stommarket24.repo.ClinicMemberRepository;
import com.stommarket24.repo.ProductRepository;
import com.stommarket24.service.InvitationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** User status (NEW/VERIFIED) by SMS code, and clinic invitations through in-account notifications. */
@SpringBootTest
@ActiveProfiles("autotest")
@AutoConfigureMockMvc
class VerificationAndInvitationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired ProductRepository products;
    @Autowired AppUserRepository users;
    @Autowired ClinicMemberRepository members;
    @Autowired InvitationService invitations;
    @Autowired JdbcTemplate jdbc;

    private MockHttpSession register(String type, String clinic) throws Exception {
        String body = """
                {"email":"%s@test.am","password":"secret123","name":"User","phone":"%s","account_type":"%s"%s}"""
                .formatted(UUID.randomUUID(), TestPhones.unique(), type, clinic == null ? "" : ",\"clinic_name\":\"" + clinic + "\"");
        return (MockHttpSession) mvc.perform(post("/api/v1/account/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("NEW"))
                .andReturn().getRequest().getSession(false);
    }

    private JsonNode read(org.springframework.test.web.servlet.ResultActions r) throws Exception {
        return json.readTree(r.andReturn().getResponse().getContentAsString());
    }

    private JsonNode me(MockHttpSession s) throws Exception { return read(mvc.perform(get("/api/v1/account/me").session(s)).andExpect(status().isOk())); }

    private org.springframework.test.web.servlet.ResultActions postJson(String url, MockHttpSession s, String body) throws Exception {
        var b = post(url).contentType(MediaType.APPLICATION_JSON).content(body);
        return mvc.perform(s == null ? b : b.session(s));
    }

    private String order() {
        long id = products.findBySlug("optibond-fl").orElseThrow().getId();
        return """
                {"name":"Doc","phone":"+374 99 000000","country":"AM","city":"Ереван","address":"ул. 1","clinic":"Smile","items":[{"id":%d,"qty":1}]}""".formatted(id);
    }

    /* ---------------- phone verification ---------------- */

    @Test
    void firstOrderNeedsAConfirmedPhoneOnlyOnce() throws Exception {
        MockHttpSession s = register("CUSTOMER", null);
        // NEW user: can use the account, but not order
        mvc.perform(get("/api/v1/account/orders").session(s)).andExpect(status().isOk());
        postJson("/api/v1/orders", s, order()).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("phone_verification_required"));
        // the phone can't be "confirmed" by editing the profile
        mvc.perform(patch("/api/v1/account/me").session(s).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"New name\",\"phone\":\"+37411111111\"}")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("NEW")).andExpect(jsonPath("$.phone").value(me(s).get("phone").asText()));

        String phone = TestPhones.verify(mvc, json, s);
        JsonNode me = me(s);
        assertEquals("VERIFIED", me.get("status").asText());
        assertEquals(phone, me.get("phone").asText());
        assertTrue(me.get("phone_verified").asBoolean());
        // two orders in a row, no second confirmation
        postJson("/api/v1/orders", s, order()).andExpect(status().isCreated());
        postJson("/api/v1/orders", s, order()).andExpect(status().isCreated());
        // guest checkout is unchanged
        postJson("/api/v1/orders", null, order()).andExpect(status().isCreated());
    }

    @Test
    void wrongCodesAreCountedAndTheCodeBurnsAfterFive() throws Exception {
        MockHttpSession s = register("CUSTOMER", null);
        String phone = TestPhones.unique();
        String code = read(postJson("/api/v1/account/phone/send", s, "{\"phone\":\"" + phone + "\"}").andExpect(status().isOk())).get("dev_code").asText();
        String wrong = code.equals("000000") ? "111111" : "000000";
        postJson("/api/v1/account/phone/send", s, "{\"phone\":\"" + phone + "\"}").andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.error").value("resend_too_soon"));
        for (int left = 4; left >= 1; left--) {
            postJson("/api/v1/account/phone/verify", s, "{\"code\":\"" + wrong + "\"}").andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.attempts_left").value(left));
        }
        postJson("/api/v1/account/phone/verify", s, "{\"code\":\"" + wrong + "\"}").andExpect(status().isTooManyRequests());
        // even the right code doesn't work any more
        postJson("/api/v1/account/phone/verify", s, "{\"code\":\"" + code + "\"}").andExpect(status().isTooManyRequests());
        assertEquals("NEW", me(s).get("status").asText());
    }

    @Test
    void expiredCodeAndBadInputAreRejected() throws Exception {
        MockHttpSession s = register("CUSTOMER", null);
        postJson("/api/v1/account/phone/verify", s, "{\"code\":\"123456\"}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("no_active_code"));
        postJson("/api/v1/account/phone/send", s, "{\"phone\":\"abc\"}").andExpect(status().isBadRequest());
        String code = read(postJson("/api/v1/account/phone/send", s, "{\"phone\":\"" + TestPhones.unique() + "\"}")).get("dev_code").asText();
        jdbc.update("update phone_verification set expires_at = ? where user_id = ?",
                java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().minusMinutes(1)), me(s).get("id").asLong());
        postJson("/api/v1/account/phone/verify", s, "{\"code\":\"" + code + "\"}").andExpect(status().isGone());
        // anonymous calls are refused
        postJson("/api/v1/account/phone/send", null, "{\"phone\":\"+37491000000\"}").andExpect(status().isUnauthorized());
    }

    @Test
    void aConfirmedNumberBelongsToOneAccount() throws Exception {
        MockHttpSession a = register("CUSTOMER", null), b = register("CUSTOMER", null);
        String phone = TestPhones.verify(mvc, json, a);
        postJson("/api/v1/account/phone/send", b, "{\"phone\":\"" + phone + "\"}").andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("phone_taken"));
    }

    /* ---------------- invitations ---------------- */

    private long clinicOf(MockHttpSession owner) throws Exception { return me(owner).get("clinics").get(0).get("id").asLong(); }

    private long invite(MockHttpSession owner, long clinicId, long userId) throws Exception {
        return read(postJson("/api/v1/clinics/" + clinicId + "/invitations", owner, "{\"user_id\":" + userId + "}")
                .andExpect(status().isCreated())).get("id").asLong();
    }

    @Test
    void declineReInviteCancelAndRemoval() throws Exception {
        MockHttpSession owner = register("CLINIC_OWNER", "Decline Clinic");
        MockHttpSession doc = register("CUSTOMER", null);
        long clinicId = clinicOf(owner), ownerId = me(owner).get("id").asLong(), docId = me(doc).get("id").asLong();

        postJson("/api/v1/clinics/" + clinicId + "/invitations", owner, "{\"user_id\":" + ownerId + "}").andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("cannot_invite_self"));
        long inv = invite(owner, clinicId, docId);
        postJson("/api/v1/clinics/" + clinicId + "/invitations", owner, "{\"user_id\":" + docId + "}").andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("already_invited"));

        // the invitation has its own status; the user's status is untouched
        postJson("/api/v1/account/invitations/" + inv + "/decline", doc, "").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DECLINED"));
        assertEquals("NEW", me(doc).get("status").asText());
        assertEquals(0, me(doc).get("clinics").size());
        assertEquals("INVITATION_DECLINED", read(mvc.perform(get("/api/v1/account/notifications").session(owner))).get("items").get(0).get("type").asText());

        // invite again -> same row reopened; owner cancels -> invitee can't accept
        assertEquals(inv, invite(owner, clinicId, docId));
        mvc.perform(delete("/api/v1/clinics/" + clinicId + "/invitations/" + inv).session(owner)).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        postJson("/api/v1/account/invitations/" + inv + "/accept", doc, "").andExpect(status().isConflict());

        // invite, accept, then removal -> notification and no more access
        invite(owner, clinicId, docId);
        postJson("/api/v1/account/invitations/" + inv + "/accept", doc, "").andExpect(status().isOk());
        postJson("/api/v1/clinics/" + clinicId + "/invitations", owner, "{\"user_id\":" + docId + "}").andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("already_member"));
        mvc.perform(delete("/api/v1/clinics/" + clinicId + "/members/" + docId).session(owner)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/clinics/" + clinicId + "/cart").session(doc)).andExpect(status().isForbidden());
        JsonNode notes = read(mvc.perform(get("/api/v1/account/notifications").session(doc)));
        assertEquals("REMOVED_FROM_CLINIC", notes.get("items").get(0).get("type").asText());

        // notifications: read-all, and someone else's notification is invisible
        long docNote = notes.get("items").get(0).get("id").asLong();
        postJson("/api/v1/account/notifications/" + docNote + "/read", owner, "").andExpect(status().isNotFound());
        postJson("/api/v1/account/notifications/read-all", doc, "").andExpect(status().isOk());
        mvc.perform(get("/api/v1/account/notifications/unread-count").session(doc)).andExpect(jsonPath("$.unread").value(0));
    }

    @Test
    void onlyTheOwnerSearchesAndSearchIsExactAndMasked() throws Exception {
        MockHttpSession owner = register("CLINIC_OWNER", "Search Clinic");
        MockHttpSession doc = register("CUSTOMER", null), stranger = register("CUSTOMER", null);
        long clinicId = clinicOf(owner);
        JsonNode docMe = me(doc);
        String email = docMe.get("email").asText();

        JsonNode hit = read(mvc.perform(get("/api/v1/clinics/" + clinicId + "/user-search").param("q", email.toUpperCase()).session(owner)).andExpect(status().isOk()));
        assertEquals(1, hit.size());
        assertFalse(hit.get(0).get("email").asText().equals(email));   // masked
        assertTrue(hit.get(0).get("email").asText().contains("***"));
        // partial text finds nobody
        assertEquals(0, read(mvc.perform(get("/api/v1/clinics/" + clinicId + "/user-search").param("q", "test.am").session(owner))).size());
        // unconfirmed phone isn't searchable, a confirmed one is
        assertEquals(0, read(mvc.perform(get("/api/v1/clinics/" + clinicId + "/user-search").param("q", docMe.get("phone").asText()).session(owner))).size());
        String phone = TestPhones.verify(mvc, json, doc);
        assertEquals(docMe.get("id").asLong(), read(mvc.perform(get("/api/v1/clinics/" + clinicId + "/user-search").param("q", phone).session(owner))).get(0).get("id").asLong());
        // non-owners
        mvc.perform(get("/api/v1/clinics/" + clinicId + "/user-search").param("q", email).session(stranger)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/clinics/" + clinicId + "/invitations").session(stranger)).andExpect(status().isForbidden());
    }

    @Test
    void parallelAcceptsCreateOneMembership() throws Exception {
        MockHttpSession owner = register("CLINIC_OWNER", "Race Clinic");
        MockHttpSession doc = register("CUSTOMER", null);
        long clinicId = clinicOf(owner), docId = me(doc).get("id").asLong();
        long inv = invite(owner, clinicId, docId);
        AppUser docUser = users.findById(docId).orElseThrow();

        ExecutorService pool = Executors.newFixedThreadPool(8);
        CountDownLatch go = new CountDownLatch(1);
        AtomicInteger ok = new AtomicInteger(), conflict = new AtomicInteger();
        List<Future<?>> fs = new ArrayList<>();
        for (int i = 0; i < 8; i++) fs.add(pool.submit(() -> {
            go.await();
            try { invitations.accept(docUser, inv); ok.incrementAndGet(); }
            catch (com.stommarket24.web.ApiException e) { conflict.incrementAndGet(); }
            return null;
        }));
        go.countDown();
        for (Future<?> f : fs) f.get(60, TimeUnit.SECONDS);
        pool.shutdown();
        assertEquals(1, ok.get());
        assertEquals(7, conflict.get());
        assertEquals(2, members.findByClinicIdOrderByIdAsc(clinicId).size());
    }
}
