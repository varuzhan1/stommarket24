package com.stommarket24.web;

import com.stommarket24.domain.AppUser;
import com.stommarket24.domain.ClinicMember;
import com.stommarket24.repo.OrderRepository;
import com.stommarket24.service.AccountService;
import com.stommarket24.service.ClinicService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Registration and the personal account. */
@Tag(name = "Личный кабинет")
@RestController
@RequestMapping("/api/v1/account")
public class AccountController {
    private final AccountService accounts;
    private final ClinicService clinics;
    private final OrderRepository orders;
    private final SessionLogin sessionLogin;

    public AccountController(AccountService accounts, ClinicService clinics, OrderRepository orders, SessionLogin sessionLogin) {
        this.accounts = accounts; this.clinics = clinics; this.orders = orders; this.sessionLogin = sessionLogin;
    }

    /** Creates the account and signs it in (session cookie). */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Object> register(@RequestBody AccountService.Registration r, HttpServletRequest req, HttpServletResponse res) {
        AppUser u = accounts.register(r);
        sessionLogin.login(u.getEmail(), r.password(), req, res);
        return profile(u);
    }

    @GetMapping("/me")
    Map<String, Object> me(Authentication auth) { return profile(accounts.current(auth)); }

    @PatchMapping("/me")
    Map<String, Object> update(@RequestBody Map<String, String> body, Authentication auth) {
        return profile(accounts.updateProfile(accounts.current(auth), body.get("name"), body.get("phone")));
    }

    @GetMapping("/orders")
    List<Map<String, Object>> myOrders(Authentication auth) {
        AppUser u = accounts.current(auth);
        return orders.findByUserIdOrderByIdDesc(u.getId()).stream().map(OrderViews::summary).toList();
    }

    private Map<String, Object> profile(AppUser u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.getId());
        m.put("email", u.getEmail());
        m.put("name", u.getName());
        m.put("phone", u.getPhone());
        m.put("account_type", u.getAccountType());
        m.put("clinics", clinics.memberships(u).stream().map(AccountController::membership).toList());
        return m;
    }

    static Map<String, Object> membership(ClinicMember m) {
        return Map.of("id", m.getClinic().getId(), "name", m.getClinic().getName(), "role", m.getRole());
    }
}
