package com.stommarket24.service;

import com.stommarket24.domain.PushDevice;
import com.stommarket24.domain.Role;
import com.stommarket24.repo.PushDeviceRepository;
import com.stommarket24.web.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Push notifications, one design for iOS and Android: both apps register a Firebase Cloud Messaging token,
 * and the server sends through FCM. Until FCM is switched on (app.push.enabled=true plus credentials, after the apps
 * are published), messages are only written to the log, so the rest of the shop already calls this service as it will later.
 */
@Service
public class PushService {
    private static final Logger log = LoggerFactory.getLogger(PushService.class);
    private static final Set<String> PLATFORMS = Set.of("ios", "android", "web");

    /** Fired by OrderService when a new order is saved; handled after the commit. */
    public record OrderPlaced(String number, String customerName, long total, String currency) {}

    private final PushDeviceRepository devices;
    private final boolean enabled;

    public PushService(PushDeviceRepository devices, @Value("${app.push.enabled:false}") boolean enabled) {
        this.devices = devices; this.enabled = enabled;
    }

    public boolean enabled() { return enabled; }

    /** Saves (or moves to this account) the phone's FCM token. */
    @Transactional
    public void register(Long userId, String token, String platform, String lang) {
        String t = token == null ? "" : token.strip();
        if (t.isEmpty() || t.length() > 512) throw new ApiException(HttpStatus.BAD_REQUEST, "bad_token");
        String p = platform == null ? "" : platform.strip().toLowerCase();
        if (!PLATFORMS.contains(p)) throw new ApiException(HttpStatus.BAD_REQUEST, "bad_platform");
        String l = lang != null && Set.of("ru", "hy", "en", "ka").contains(lang) ? lang : null;
        devices.findByToken(t).ifPresentOrElse(d -> d.reassign(userId, p, l), () -> devices.save(new PushDevice(userId, t, p, l)));
    }

    public void unregister(Long userId, String token) {
        if (token != null) devices.deleteByTokenAndUserId(token.strip(), userId);
    }

    /** Every admin's phones get "new order". */
    @TransactionalEventListener
    public void onOrderPlaced(OrderPlaced e) {
        try {
            String body = e.customerName() + (e.total() > 0 ? " · " + e.total() + " " + e.currency() : "");
            send(devices.findByUserRole(Role.ADMIN), "Новый заказ " + e.number(), body, Map.of("type", "order", "number", e.number()));
        } catch (RuntimeException ex) {
            log.warn("Push for order {} failed: {}", e.number(), ex.getMessage());
        }
    }

    /** Admin "send to all". Returns how many devices it was addressed to. */
    public int broadcast(String title, String body) {
        String t = title == null ? "" : title.strip();
        String b = body == null ? "" : body.strip();
        if (t.isEmpty() || t.length() > 100 || b.length() > 500) throw new ApiException(HttpStatus.BAD_REQUEST, "bad_message");
        List<PushDevice> all = devices.findAll();
        send(all, t, b, Map.of("type", "broadcast"));
        return all.size();
    }

    private void send(List<PushDevice> to, String title, String body, Map<String, String> data) {
        // FCM HTTP v1 (one request per token) goes here once the apps are published and app.push.enabled is set.
        log.info("Push {} → {} device(s): {} — {} {}", enabled ? "queued" : "(disabled, log only)", to.size(), title, body, data);
    }
}
