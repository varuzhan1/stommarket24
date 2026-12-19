package com.stommarket24.web;

import com.stommarket24.domain.AppUser;
import com.stommarket24.domain.ClinicInvitation;
import com.stommarket24.domain.ClinicMember;
import com.stommarket24.domain.Notification;
import com.stommarket24.repo.OrderRepository;
import com.stommarket24.service.AccountService;
import com.stommarket24.service.ClinicService;
import com.stommarket24.service.InvitationService;
import com.stommarket24.service.NotificationService;
import com.stommarket24.service.PhoneVerificationService;
import com.stommarket24.service.PushService;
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
    private final PhoneVerificationService phones;
    private final NotificationService notifications;
    private final InvitationService invitations;
    private final PushService push;

    public AccountController(AccountService accounts, ClinicService clinics, OrderRepository orders, SessionLogin sessionLogin,
                             PhoneVerificationService phones, NotificationService notifications, InvitationService invitations,
                             PushService push) {
        this.accounts = accounts; this.clinics = clinics; this.orders = orders; this.sessionLogin = sessionLogin;
        this.phones = phones; this.notifications = notifications; this.invitations = invitations;
        this.push = push;
    }

    /** The app registers its push token (FCM, the same for iOS and Android): {token, platform: ios|android, lang}. */
    @PostMapping("/push-token")
    Map<String, Object> pushToken(@RequestBody Map<String, String> body, Authentication auth) {
        push.register(accounts.current(auth).getId(), body.get("token"), body.get("platform"), body.get("lang"));
        return Map.of("ok", true, "enabled", push.enabled());
    }

    /** Sign-out on the phone: this token stops getting pushes. */
    @DeleteMapping("/push-token")
    Map<String, Object> dropPushToken(@RequestParam String token, Authentication auth) {
        push.unregister(accounts.current(auth).getId(), token);
        return Map.of("ok", true);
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
        return profile(accounts.updateProfile(accounts.current(auth), body.get("name"), body.get("clinic_name"), body.get("clinic_address")));
    }

    /** Deletes the account (password required) and ends the session. Used by the app's "Delete account". */
    @PostMapping("/delete")
    Map<String, Object> delete(@RequestBody Map<String, String> body, Authentication auth, HttpServletRequest req) {
        accounts.deleteAccount(accounts.current(auth), body.get("password"));
        var s = req.getSession(false);
        if (s != null) s.invalidate();
        org.springframework.security.core.context.SecurityContextHolder.clearContext();
        return Map.of("ok", true);
    }

    /* ---------- phone confirmation: NEW -> VERIFIED ---------- */

    /** Sends a 6-digit code. In local mode (app.sms.provider=log) the response also has dev_code. */
    @PostMapping("/phone/send")
    Map<String, Object> sendCode(@RequestBody Map<String, String> body, Authentication auth) {
        return phones.send(accounts.current(auth), body.get("phone"));
    }

    @PostMapping("/phone/verify")
    Map<String, Object> verifyCode(@RequestBody Map<String, String> body, Authentication auth) {
        return profile(phones.verify(accounts.current(auth), body.get("code")));
    }

    /* ---------- notifications ---------- */

    @GetMapping("/notifications")
    Map<String, Object> notifications(Authentication auth) {
        AppUser u = accounts.current(auth);
        return Map.of("unread", notifications.unread(u),
                "items", notifications.list(u).stream().map(AccountController::notification).toList());
    }

    /** Cheap call for the header badge. */
    @GetMapping("/notifications/unread-count")
    Map<String, Object> unread(Authentication auth) {
        return Map.of("unread", notifications.unread(accounts.current(auth)));
    }

    @PostMapping("/notifications/{id}/read")
    Map<String, Object> read(@PathVariable Long id, Authentication auth) {
        notifications.markRead(accounts.current(auth), id);
        return Map.of("ok", true);
    }

    @PostMapping("/notifications/read-all")
    Map<String, Object> readAll(Authentication auth) {
        return Map.of("updated", notifications.markAllRead(accounts.current(auth)));
    }

    /* ---------- invitations addressed to me ---------- */

    @GetMapping("/invitations")
    List<Map<String, Object>> myInvitations(Authentication auth) {
        return invitations.mine(accounts.current(auth)).stream().map(AccountController::invitation).toList();
    }

    @PostMapping("/invitations/{id}/accept")
    Map<String, Object> accept(@PathVariable Long id, Authentication auth) {
        return invitation(invitations.accept(accounts.current(auth), id));
    }

    @PostMapping("/invitations/{id}/decline")
    Map<String, Object> decline(@PathVariable Long id, Authentication auth) {
        return invitation(invitations.decline(accounts.current(auth), id));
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
        m.put("roles", u.getRoles().stream().map(Enum::name).sorted().toList());   // e.g. ["ADMIN"]: the site shows the admin panel button
        m.put("clinic_name", u.getClinicName());
        m.put("clinic_address", u.getClinicAddress());
        m.put("status", u.getStatus());
        m.put("phone_verified", u.isVerified());
        m.put("phone_verified_at", u.getPhoneVerifiedAt());
        m.put("unread_notifications", notifications.unread(u));
        m.put("clinics", clinics.memberships(u).stream().map(AccountController::membership).toList());
        return m;
    }

    static Map<String, Object> invitation(ClinicInvitation i) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", i.getId());
        m.put("status", i.getStatus());
        m.put("clinic", Map.of("id", i.getClinic().getId(), "name", i.getClinic().getName()));
        m.put("invited_by", i.getInvitedBy().getName());
        m.put("invitee", Map.of("id", i.getInvitee().getId(), "name", i.getInvitee().getName(), "email", maskEmail(i.getInvitee().getEmail())));
        m.put("created_at", i.getCreatedAt());
        m.put("responded_at", i.getRespondedAt());
        return m;
    }

    static Map<String, Object> notification(Notification n) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", n.getId());
        m.put("type", n.getType());
        m.put("clinic_name", n.getClinicName());
        m.put("actor_name", n.getActorName());
        m.put("created_at", n.getCreatedAt());
        m.put("read", n.getReadAt() != null);
        if (n.getInvitation() != null) {
            m.put("invitation", Map.of("id", n.getInvitation().getId(), "status", n.getInvitation().getStatus(),
                    "clinic_id", n.getInvitation().getClinic().getId()));
        }
        return m;
    }

    /** ivan.petrov@mail.am -> iv***@mail.am */
    static String maskEmail(String e) {
        int at = e.indexOf('@');
        if (at <= 0) return "***";
        return e.substring(0, Math.min(2, at)) + "***" + e.substring(at);
    }

    static Map<String, Object> membership(ClinicMember m) {
        return Map.of("id", m.getClinic().getId(), "name", m.getClinic().getName(), "role", m.getRole());
    }
}
