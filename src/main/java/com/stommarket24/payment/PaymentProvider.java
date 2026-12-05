package com.stommarket24.payment;

import com.stommarket24.domain.CustomerOrder;

/**
 * A way to pay for an order. Today only {@link CashPaymentProvider} exists.
 * To add online payments (Idram, Ameriabank vPOS, ArCa, TBC/BoG for Georgia, Stripe...):
 * create a @Component implementing this interface and add its id to app.payment.methods.
 */
public interface PaymentProvider {
    String id();

    /** true if the customer must be redirected to pay online. */
    boolean online();

    PaymentResult createPayment(CustomerOrder order);

    record PaymentResult(String status, String redirectUrl, String ref) {
        public static PaymentResult pending() { return new PaymentResult("PENDING", null, null); }
    }
}
