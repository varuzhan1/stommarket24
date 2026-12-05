package com.stommarket24.web;

import com.stommarket24.domain.*;
import com.stommarket24.repo.OrderRepository;
import com.stommarket24.service.AccountService;
import com.stommarket24.service.ClinicService;
import com.stommarket24.service.GroupCartService;
import com.stommarket24.service.InvitationService;
import com.stommarket24.service.OrderService;
import com.stommarket24.web.Dtos.OrderRequest;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/** Clinics, doctor invitations and the shared (group) cart. */
@Tag(name = "Клиники и групповая корзина")
@RestController
@RequestMapping("/api/v1/clinics")
public class ClinicController {
    private final AccountService accounts;
    private final ClinicService clinics;
    private final GroupCartService carts;
    private final OrderRepository orders;
    private final InvitationService invitations;

    public ClinicController(AccountService accounts, ClinicService clinics, GroupCartService carts, OrderRepository orders,
                            InvitationService invitations) {
        this.accounts = accounts; this.clinics = clinics; this.carts = carts; this.orders = orders; this.invitations = invitations;
    }

    @GetMapping
    List<Map<String, Object>> mine(Authentication auth) {
        return clinics.memberships(accounts.current(auth)).stream().map(AccountController::membership).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Object> create(@RequestBody Map<String, String> body, Authentication auth) {
        Clinic c = clinics.create(accounts.current(auth), body.get("name"));
        return Map.of("id", c.getId(), "name", c.getName(), "role", ClinicRole.OWNER);
    }

    @GetMapping("/{id}")
    Map<String, Object> clinic(@PathVariable Long id, Authentication auth) {
        AppUser u = accounts.current(auth);
        ClinicMember me = clinics.requireMember(u, id);
        List<Map<String, Object>> members = clinics.members(u, id).stream().map(m -> Map.<String, Object>of(
                "user_id", m.getUser().getId(), "name", m.getUser().getName(), "email", m.getUser().getEmail(),
                "role", m.getRole(), "joined_at", m.getJoinedAt())).toList();
        return Map.of("id", id, "name", me.getClinic().getName(), "my_role", me.getRole(), "members", members);
    }

    /* ---------- invitations (owner) ---------- */

    /** Exact e-mail or confirmed phone. Returns masked e-mails only. */
    @GetMapping("/{id}/user-search")
    List<Map<String, Object>> search(@PathVariable Long id, @RequestParam("q") String q, Authentication auth) {
        return invitations.search(accounts.current(auth), id, q).stream().map(f -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", f.user().getId());
            m.put("name", f.user().getName());
            m.put("email", AccountController.maskEmail(f.user().getEmail()));
            m.put("member", f.member());
            m.put("invitation_status", f.invitation());
            return m;
        }).toList();
    }

    @GetMapping("/{id}/invitations")
    List<Map<String, Object>> invitations(@PathVariable Long id, Authentication auth) {
        return invitations.forClinic(accounts.current(auth), id).stream().map(AccountController::invitation).toList();
    }

    @PostMapping("/{id}/invitations")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Object> invite(@PathVariable Long id, @RequestBody Map<String, Long> body, Authentication auth) {
        return AccountController.invitation(invitations.invite(accounts.current(auth), id, body.get("user_id")));
    }

    @DeleteMapping("/{id}/invitations/{invitationId}")
    Map<String, Object> cancel(@PathVariable Long id, @PathVariable Long invitationId, Authentication auth) {
        return AccountController.invitation(invitations.cancel(accounts.current(auth), id, invitationId));
    }

    @DeleteMapping("/{id}/members/{userId}")
    Map<String, Object> removeMember(@PathVariable Long id, @PathVariable Long userId, Authentication auth) {
        clinics.removeMember(accounts.current(auth), id, userId);
        return Map.of("ok", true);
    }

    @GetMapping("/{id}/orders")
    List<Map<String, Object>> clinicOrders(@PathVariable Long id, Authentication auth) {
        clinics.requireOwner(accounts.current(auth), id);
        return orders.findByClinicIdOrderByIdDesc(id).stream().map(OrderViews::summary).toList();
    }

    /* ---------- group cart ---------- */

    @GetMapping("/{id}/cart")
    Map<String, Object> cart(@PathVariable Long id, Authentication auth) {
        AppUser u = accounts.current(auth);
        GroupCartService.View v = carts.view(u, id);
        long total = 0;
        boolean priceRequests = false;
        List<Map<String, Object>> lines = new ArrayList<>();
        for (GroupCartItem i : v.items()) {
            Product p = i.getProduct();
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", i.getId());
            m.put("qty", i.getQty());
            m.put("added_by", Map.of("id", i.getAddedBy().getId(), "name", i.getAddedBy().getName()));
            m.put("can_edit", v.myRole() == ClinicRole.OWNER || i.getAddedBy().getId().equals(u.getId()));
            m.put("product", Dtos.ProductDto.of(p));
            lines.add(m);
            if (p.getPrice() == null) priceRequests = true; else total += p.getPrice() * i.getQty();
        }
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("clinic", Map.of("id", id, "name", v.clinic().getName()));
        res.put("my_role", v.myRole());
        res.put("can_checkout", v.myRole() == ClinicRole.OWNER);
        res.put("items", lines);
        res.put("total", total);
        res.put("has_price_requests", priceRequests);
        return res;
    }

    @PostMapping("/{id}/cart/items")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Object> add(@PathVariable Long id, @RequestBody Dtos.OrderLine line, Authentication auth) {
        GroupCartItem i = carts.add(accounts.current(auth), id, line.id(), line.qty());
        return Map.of("id", i.getId(), "qty", i.getQty());
    }

    @PatchMapping("/{id}/cart/items/{itemId}")
    Map<String, Object> change(@PathVariable Long id, @PathVariable Long itemId, @RequestBody Map<String, Integer> body, Authentication auth) {
        carts.changeQty(accounts.current(auth), id, itemId, body.get("qty"));
        return Map.of("ok", true);
    }

    @DeleteMapping("/{id}/cart/items/{itemId}")
    Map<String, Object> remove(@PathVariable Long id, @PathVariable Long itemId, Authentication auth) {
        carts.remove(accounts.current(auth), id, itemId);
        return Map.of("ok", true);
    }

    /** Only the clinic owner. Body: delivery details (same fields as a normal order, items are taken from the cart). */
    @PostMapping("/{id}/cart/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Object> checkout(@PathVariable Long id, @RequestBody OrderRequest delivery, Authentication auth) {
        OrderService.Created c = carts.checkout(accounts.current(auth), id, delivery);
        CustomerOrder o = c.order();
        return Map.of("number", o.getNumber(), "total", o.getTotal(), "currency", o.getCurrency(),
                "has_price_requests", o.isHasPriceRequests());
    }
}
