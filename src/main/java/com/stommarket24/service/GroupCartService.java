package com.stommarket24.service;

import com.stommarket24.domain.*;
import com.stommarket24.repo.*;
import com.stommarket24.web.ApiException;
import com.stommarket24.web.Dtos.OrderLine;
import com.stommarket24.web.Dtos.OrderRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * The clinic's shared cart.
 *
 * <p>Concurrency: every write (add, change, remove, checkout) first takes {@code SELECT ... FOR UPDATE}
 * on the clinic's group_cart row. So two doctors adding the same product at once can't lose an update,
 * and an item added while the owner is checking out either makes it into that order or waits and lands
 * in the (now empty) cart for the next one — never half-ordered. Reads don't lock.
 */
@Service
public class GroupCartService {
    private final ClinicService clinics;
    private final GroupCartRepository carts;
    private final GroupCartItemRepository items;
    private final ProductRepository products;
    private final AppUserRepository users;
    private final OrderService orders;

    public GroupCartService(ClinicService clinics, GroupCartRepository carts, GroupCartItemRepository items,
                            ProductRepository products, AppUserRepository users, OrderService orders) {
        this.clinics = clinics; this.carts = carts; this.items = items; this.products = products; this.users = users; this.orders = orders;
    }

    public record View(Clinic clinic, ClinicRole myRole, List<GroupCartItem> items) {}

    @Transactional(readOnly = true)
    public View view(AppUser u, Long clinicId) {
        ClinicMember m = clinics.requireMember(u, clinicId);
        GroupCart cart = carts.findByClinicId(clinicId).orElseThrow();
        List<GroupCartItem> list = items.findByCartIdOrderByIdAsc(cart.getId());
        list.forEach(i -> { i.getProduct().getNameRu(); i.getAddedBy().getName(); });
        return new View(m.getClinic(), m.getRole(), list);
    }

    @Transactional
    public GroupCartItem add(AppUser u, Long clinicId, Long productId, Integer qty) {
        clinics.requireMember(u, clinicId);
        int q = qty == null ? 1 : qty;
        if (q < 1 || q > 999) throw new ApiException(HttpStatus.BAD_REQUEST, "bad_qty");
        Product p = productId == null ? null : products.findById(productId).orElse(null);
        if (p == null || !p.isActive()) throw new ApiException(HttpStatus.NOT_FOUND, "product_not_found");
        GroupCart cart = lock(clinicId);
        GroupCartItem line = items.findByCartIdAndProductIdAndAddedById(cart.getId(), p.getId(), u.getId())
                .orElseGet(() -> new GroupCartItem(cart, p, users.getReferenceById(u.getId()), 0));
        line.setQty(Math.min(999, line.getQty() + q));
        cart.touch();
        return items.save(line);
    }

    @Transactional
    public void changeQty(AppUser u, Long clinicId, Long itemId, Integer qty) {
        ClinicMember m = clinics.requireMember(u, clinicId);
        if (qty == null || qty < 1 || qty > 999) throw new ApiException(HttpStatus.BAD_REQUEST, "bad_qty");
        GroupCart cart = lock(clinicId);
        GroupCartItem i = editable(m, cart, itemId);
        i.setQty(qty);
        cart.touch();
    }

    @Transactional
    public void remove(AppUser u, Long clinicId, Long itemId) {
        ClinicMember m = clinics.requireMember(u, clinicId);
        GroupCart cart = lock(clinicId);
        items.delete(editable(m, cart, itemId));
        cart.touch();
    }

    /**
     * Only the owner. Locks the cart, turns all lines into one order (same product from several doctors
     * becomes one line), reserves stock and empties the cart — all in one transaction. If stock is short
     * the whole thing rolls back and the cart stays as it was.
     */
    @Transactional
    public OrderService.Created checkout(AppUser u, Long clinicId, OrderRequest delivery) {
        clinics.requireOwner(u, clinicId);
        GroupCart cart = lock(clinicId);
        List<GroupCartItem> lines = items.findByCartIdOrderByIdAsc(cart.getId());
        if (lines.isEmpty()) throw new ApiException(HttpStatus.BAD_REQUEST, "cart_empty");
        Map<Long, Integer> qty = new TreeMap<>();
        lines.forEach(i -> qty.merge(i.getProduct().getId(), i.getQty(), (a, b) -> Math.min(999, a + b)));
        List<OrderLine> orderLines = qty.entrySet().stream().map(e -> new OrderLine(e.getKey(), e.getValue())).toList();
        OrderRequest req = new OrderRequest(delivery.name(), delivery.phone(), delivery.email(),
                delivery.clinic() == null || delivery.clinic().isBlank() ? cart.getClinic().getName() : delivery.clinic(),
                delivery.country(), delivery.city(), delivery.address(), delivery.comment(), delivery.paymentMethod(),
                delivery.lang(), orderLines);
        OrderService.Created created = orders.create(req, u.getId(), clinicId);
        items.deleteAll(lines);
        cart.touch();
        return created;
    }

    private GroupCart lock(Long clinicId) {
        return carts.lockByClinicId(clinicId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found"));
    }

    /** Owner may edit any line; a doctor only their own. */
    private GroupCartItem editable(ClinicMember m, GroupCart cart, Long itemId) {
        GroupCartItem i = items.findById(itemId).filter(x -> x.getCart().getId().equals(cart.getId()))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found"));
        if (m.getRole() != ClinicRole.OWNER && !i.getAddedBy().getId().equals(m.getUser().getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "not_your_item");
        }
        return i;
    }
}
