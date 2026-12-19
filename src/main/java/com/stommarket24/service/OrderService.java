package com.stommarket24.service;

import com.stommarket24.domain.*;
import com.stommarket24.payment.PaymentProvider;
import com.stommarket24.payment.PaymentRegistry;
import com.stommarket24.repo.AppUserRepository;
import com.stommarket24.repo.OrderRepository;
import com.stommarket24.repo.ProductRepository;
import com.stommarket24.web.ApiException;
import com.stommarket24.web.Dtos.OrderLine;
import com.stommarket24.web.Dtos.OrderRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;

import static com.stommarket24.service.Slugs.clean;

@Service
public class OrderService {
    private static final Set<String> COUNTRIES = Set.of("AM", "GE");
    private static final Pattern PHONE = Pattern.compile("^[+\\d][\\d\\s()-]{5,}$");
    private static final SecureRandom RND = new SecureRandom();

    private final OrderRepository orders;
    private final ProductRepository products;
    private final PaymentRegistry payments;
    private final AppUserRepository users;
    private final String currency;
    private final ApplicationEventPublisher events;

    public OrderService(OrderRepository orders, ProductRepository products, PaymentRegistry payments, AppUserRepository users,
                        @Value("${app.currency:AMD}") String currency, ApplicationEventPublisher events) {
        this.orders = orders; this.products = products; this.payments = payments; this.users = users; this.currency = currency;
        this.events = events;
    }

    public record Created(CustomerOrder order, PaymentProvider.PaymentResult payment) {}

    /** Guest checkout. */
    @Transactional
    public Created create(OrderRequest r) { return create(r, null, null); }

    /**
     * Creates the order and reserves stock in one transaction. If any line can't be reserved the
     * exception rolls back every reservation already made, so stock never goes below zero and an
     * order is never half-reserved.
     */
    @Transactional
    public Created create(OrderRequest r, Long userId, Long clinicId) {
        // A signed-in customer must confirm the phone once before the first order (NEW -> VERIFIED).
        // Checked here, in the one place every order goes through (own checkout and the clinic's group checkout).
        AppUser customer = null;
        if (userId != null) {
            customer = users.findById(userId).orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "customers_only"));
            if (!customer.isVerified()) throw new ApiException(HttpStatus.FORBIDDEN, Map.of("error", "phone_verification_required", "status", customer.getStatus()));
        }
        Map<String, String> errors = new LinkedHashMap<>();
        String name = clean(r.name(), 120), phone = clean(r.phone(), 40), city = clean(r.city(), 80);
        // Clinic name and clinic (delivery) address are required for every order. If the form leaves them empty,
        // they come from the profile. Values typed at checkout are stored in this order only; the profile is not changed.
        String clinic = clean(r.clinic(), 120), address = clean(r.address(), 300);
        if (customer != null) {
            if (clinic == null) clinic = clean(customer.getClinicName(), 120);
            if (address == null) address = clean(customer.getClinicAddress(), 300);
        }
        String country = r.country() != null && COUNTRIES.contains(r.country()) ? r.country() : null;
        if (name == null) errors.put("name", "required");
        if (phone == null || !PHONE.matcher(phone).matches()) errors.put("phone", "invalid");
        if (country == null) errors.put("country", "required");
        if (city == null) errors.put("city", "required");
        if (address == null) errors.put("address", "required");
        if (clinic == null) errors.put("clinic", "required");
        Optional<PaymentProvider> provider = payments.get(r.paymentMethod() == null ? "cash" : r.paymentMethod());
        if (provider.isEmpty()) errors.put("paymentMethod", "unsupported");
        // Same product twice -> one line; sorted by id so concurrent orders lock rows in the same order (no deadlocks).
        SortedMap<Long, Integer> lines = new TreeMap<>();
        if (r.items() != null) {
            for (OrderLine l : r.items().stream().limit(100).toList()) {
                if (l == null || l.id() == null) continue;
                int qty = l.qty() == null ? 1 : l.qty();
                if (qty < 1 || qty > 999) { errors.put("items", "bad_qty"); continue; }
                lines.merge(l.id(), qty, (a, b) -> Math.min(999, a + b));
            }
        }
        if (lines.isEmpty() && !errors.containsKey("items")) errors.put("items", "empty");
        if (!errors.isEmpty()) throw new ApiException(HttpStatus.BAD_REQUEST, Map.of("error", "validation", "fields", errors));

        CustomerOrder o = new CustomerOrder();
        long total = 0;
        boolean priceRequests = false;
        for (var line : lines.entrySet()) {
            // Prices always come from the database, never from the browser.
            Product p = products.findById(line.getKey()).orElse(null);
            int qty = line.getValue();
            if (p == null || !p.isActive() || p.getStock() == StockStatus.out) {
                throw new ApiException(HttpStatus.CONFLICT, Map.of("error", "unavailable", "product_id", line.getKey(),
                        "product_name", p == null ? "" : p.getNameRu(), "available", 0, "requested", qty));
            }
            if (p.getStockQty() != null && products.reserve(p.getId(), qty) == 0) {
                Integer left = products.currentStock(p.getId());
                throw new ApiException(HttpStatus.CONFLICT, Map.of("error", "insufficient_stock", "product_id", p.getId(),
                        "product_name", p.getNameRu(), "available", left == null ? 0 : Math.max(0, left), "requested", qty));
            }
            o.getItems().add(new OrderItem(p.getId(), p.getNameRu(), p.getPrice(), qty));
            if (p.getPrice() == null) priceRequests = true; else total += p.getPrice() * qty;
        }
        o.setNumber(newNumber());
        o.setCustomerName(name); o.setPhone(phone); o.setCountry(country); o.setCity(city); o.setAddress(address);
        o.setEmail(clean(r.email(), 120)); o.setClinic(clinic); o.setComment(clean(r.comment(), 1000));
        o.setPaymentMethod(provider.get().id());
        o.setTotal(total); o.setHasPriceRequests(priceRequests); o.setCurrency(currency);
        o.setLang(r.lang() != null && Set.of("ru", "hy", "en", "ka").contains(r.lang()) ? r.lang() : "ru");
        o.setUserId(userId);
        o.setClinicId(clinicId);
        orders.save(o);
        // Admin push "new order" (sent after the commit; log-only until FCM is switched on).
        events.publishEvent(new PushService.OrderPlaced(o.getNumber(), name, total, currency));

        PaymentProvider.PaymentResult pay = provider.get().createPayment(o);
        if (pay.ref() != null) o.setPaymentRef(pay.ref());
        if (pay.status() != null) o.setPaymentStatus(PaymentStatus.valueOf(pay.status()));
        return new Created(o, pay);
    }

    /**
     * Admin status change. Cancelling returns the units to stock; un-cancelling reserves them again
     * (and fails with 409 if they are gone). The order row is locked, so a double click can't return stock twice.
     */
    @Transactional
    public CustomerOrder changeStatus(Long orderId, OrderStatus status, PaymentStatus paymentStatus) {
        CustomerOrder o = orders.lockById(orderId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found"));
        if (status != null && status != o.getStatus()) {
            boolean wasCancelled = o.getStatus() == OrderStatus.CANCELLED, nowCancelled = status == OrderStatus.CANCELLED;
            List<OrderItem> items = o.getItems().stream().filter(i -> i.getProductId() != null)
                    .sorted(Comparator.comparing(OrderItem::getProductId)).toList();
            if (!wasCancelled && nowCancelled) {
                items.forEach(i -> products.release(i.getProductId(), i.getQty()));
            } else if (wasCancelled && !nowCancelled) {
                for (OrderItem i : items) {
                    Integer stock = products.currentStock(i.getProductId());
                    if (stock != null && products.reserve(i.getProductId(), i.getQty()) == 0) {
                        Integer left = products.currentStock(i.getProductId());
                        throw new ApiException(HttpStatus.CONFLICT, Map.of("error", "insufficient_stock", "product_id", i.getProductId(),
                                "product_name", i.getName(), "available", left == null ? 0 : left, "requested", i.getQty()));
                    }
                }
            }
            o.setStatus(status);
        }
        if (paymentStatus != null) o.setPaymentStatus(paymentStatus);
        return o;
    }

    /** Public lookup: the order number must match the phone used at checkout. */
    @Transactional(readOnly = true)
    public Optional<CustomerOrder> lookup(String number, String phone) {
        String digits = phone == null ? "" : phone.replaceAll("\\D", "");
        return orders.findByNumber(number).filter(o -> !digits.isEmpty() && o.getPhone().replaceAll("\\D", "").equals(digits));
    }

    private String newNumber() {
        String ymd = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        String n;
        do {
            StringBuilder sb = new StringBuilder("SM").append(ymd).append('-');
            for (int i = 0; i < 4; i++) sb.append(chars.charAt(RND.nextInt(chars.length())));
            n = sb.toString();
        } while (orders.findByNumber(n).isPresent());
        return n;
    }
}
