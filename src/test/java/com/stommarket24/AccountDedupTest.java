package com.stommarket24;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stommarket24.domain.AccountType;
import com.stommarket24.domain.AppUser;
import com.stommarket24.repo.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** One account per phone: service check, database constraint, sign-in with an existing account. */
@SpringBootTest
@ActiveProfiles("autotest")
@AutoConfigureMockMvc
class AccountDedupTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired AppUserRepository users;

    private ResultActions register(String email, String phone) throws Exception {
        return mvc.perform(post("/api/v1/account/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"email":"%s","password":"secret123","name":"Doc","phone":"%s"}""".formatted(email, phone)));
    }

    private static String email() { return UUID.randomUUID() + "@test.am"; }

    @Test
    void sameNumberInAnotherFormatIsRefusedWithALoginHint() throws Exception {
        String digits = TestPhones.unique().substring(1);              // 374XXXXXXXX
        String pretty = "+" + digits.substring(0, 3) + " (" + digits.substring(3, 5) + ") " + digits.substring(5, 8) + "-" + digits.substring(8);
        String first = email();
        register(first, pretty).andExpect(status().isCreated()).andExpect(jsonPath("$.phone").value("+" + digits));
        register(email(), "+" + digits).andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("phone_taken")).andExpect(jsonPath("$.suggest").value("login"));
        register(first.toUpperCase(), TestPhones.unique()).andExpect(status().isConflict()).andExpect(jsonPath("$.error").value("email_taken"));
        register(email(), "").andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields.phone").value("required"));
        register(email(), "12ab").andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields.phone").value("invalid"));
        assertEquals(1, users.findAll().stream().filter(u -> ("+" + digits).equals(u.getPhone())).count());
    }

    @Test
    void existingCustomerSignsInWithPhoneOrEmail() throws Exception {
        String phone = TestPhones.unique(), mail = email();
        register(mail, phone).andExpect(status().isCreated());
        for (String login : List.of(mail, phone, "+" + phone.substring(1, 4) + " " + phone.substring(4))) {
            MockHttpSession s = (MockHttpSession) mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                    .content("{\"email\":\"" + login + "\",\"password\":\"secret123\"}")).andExpect(status().isOk())
                    .andReturn().getRequest().getSession(false);
            mvc.perform(get("/api/v1/account/me").session(s)).andExpect(jsonPath("$.email").value(mail));
        }
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + phone + "\",\"password\":\"wrong-pass\"}")).andExpect(status().isUnauthorized());
    }

    @Test
    void parallelSignUpsWithOneNumberCreateOneAccount() throws Exception {
        String phone = TestPhones.unique();
        ExecutorService pool = Executors.newFixedThreadPool(10);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<Integer>> fs = new ArrayList<>();
        for (int i = 0; i < 10; i++) fs.add(pool.submit(() -> {
            go.await();
            return register(email(), phone).andReturn().getResponse().getStatus();
        }));
        go.countDown();
        List<Integer> codes = new ArrayList<>();
        for (Future<Integer> f : fs) codes.add(f.get(60, TimeUnit.SECONDS));
        pool.shutdown();
        assertEquals(1, codes.stream().filter(c -> c == 201).count(), codes.toString());
        assertEquals(9, codes.stream().filter(c -> c == 409).count(), codes.toString());
        assertTrue(users.findByPhone(phone).isPresent());
    }

    @Test
    void databaseRejectsADuplicateNumberEvenWithoutTheServiceCheck() {
        String phone = TestPhones.unique();
        users.saveAndFlush(new AppUser(email(), "x", "A", phone, AccountType.CUSTOMER));
        assertThrows(DataIntegrityViolationException.class,
                () -> users.saveAndFlush(new AppUser(email(), "x", "B", phone, AccountType.CUSTOMER)));
    }

    @Test
    void cannotConfirmSomebodyElsesNumber() throws Exception {
        String taken = TestPhones.unique();
        register(email(), taken).andExpect(status().isCreated());
        MockHttpSession s = (MockHttpSession) register(email(), TestPhones.unique()).andReturn().getRequest().getSession(false);
        mvc.perform(post("/api/v1/account/phone/send").session(s).contentType(MediaType.APPLICATION_JSON)
                .content("{\"phone\":\"" + taken + "\"}")).andExpect(status().isConflict()).andExpect(jsonPath("$.error").value("phone_taken"));
    }
}
