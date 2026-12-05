package com.stommarket24.web;

import io.swagger.v3.oas.annotations.tags.Tag;
import com.stommarket24.domain.CustomerOrder;
import com.stommarket24.service.OrderService;
import com.stommarket24.web.Dtos.OrderRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "Заказы")
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final OrderService service;
    private final com.stommarket24.service.AccountService accounts;

    public OrderController(OrderService service, com.stommarket24.service.AccountService accounts) {
        this.service = service; this.accounts = accounts;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Object> create(@RequestBody OrderRequest req, org.springframework.security.core.Authentication auth) {
        // Signed-in customers get the order in their account; guests can still check out.
        OrderService.Created c = service.create(req, accounts.userIdOrNull(auth), null);
        CustomerOrder o = c.order();
        Map<String, Object> payment = new HashMap<>();
        payment.put("status", c.payment().status());
        payment.put("redirect_url", c.payment().redirectUrl());
        return Map.of("number", o.getNumber(), "total", o.getTotal(), "currency", o.getCurrency(),
                "has_price_requests", o.isHasPriceRequests(), "payment", payment);
    }

    @GetMapping("/{number}")
    Map<String, Object> status(@PathVariable String number, @RequestParam(required = false) String phone) {
        CustomerOrder o = service.lookup(number, phone).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found"));
        return Map.of("number", o.getNumber(), "status", o.getStatus(), "payment_method", o.getPaymentMethod(),
                "payment_status", o.getPaymentStatus(), "total", o.getTotal(), "currency", o.getCurrency(),
                "created_at", o.getCreatedAt(), "items", o.getItems());
    }
}
