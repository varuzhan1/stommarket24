package com.stommarket24.payment;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class PaymentRegistry {
    private final Map<String, PaymentProvider> providers = new LinkedHashMap<>();
    private final List<String> enabled;

    public PaymentRegistry(List<PaymentProvider> all, @Value("${app.payment.methods:cash}") List<String> enabled) {
        all.forEach(p -> providers.put(p.id(), p));
        this.enabled = enabled.stream().map(String::trim).filter(providers::containsKey).toList();
    }

    public Optional<PaymentProvider> get(String id) {
        return enabled.contains(id) ? Optional.of(providers.get(id)) : Optional.empty();
    }

    public List<Map<String, Object>> enabledMethods() {
        return enabled.stream().map(id -> Map.<String, Object>of("id", id, "online", providers.get(id).online())).toList();
    }
}
