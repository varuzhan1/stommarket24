package com.stommarket24.payment;

import com.stommarket24.domain.CustomerOrder;
import org.springframework.stereotype.Component;

/** Cash on delivery: nothing is charged online, the courier collects the payment. */
@Component
public class CashPaymentProvider implements PaymentProvider {
    @Override public String id() { return "cash"; }
    @Override public boolean online() { return false; }
    @Override public PaymentResult createPayment(CustomerOrder order) { return PaymentResult.pending(); }
}
