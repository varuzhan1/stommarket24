package com.stommarket24.web;

import com.stommarket24.domain.CustomerOrder;
import java.util.LinkedHashMap;
import java.util.Map;

final class OrderViews {
    private OrderViews() {}

    static Map<String, Object> summary(CustomerOrder o) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("number", o.getNumber());
        m.put("status", o.getStatus());
        m.put("payment_status", o.getPaymentStatus());
        m.put("total", o.getTotal());
        m.put("has_price_requests", o.isHasPriceRequests());
        m.put("currency", o.getCurrency());
        m.put("created_at", o.getCreatedAt());
        m.put("clinic_id", o.getClinicId());
        m.put("clinic", o.getClinic());
        m.put("city", o.getCity());
        m.put("address", o.getAddress());
        m.put("items", o.getItems());
        return m;
    }
}
