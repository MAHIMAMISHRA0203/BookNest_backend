package com.booknest.order.payment;

import com.booknest.order.exception.BookNestException;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class StripePaymentService {

    @Value("${stripe.secret-key}")
    private String secretKey;

    @Value("${stripe.currency:inr}")
    private String currency;

    @PostConstruct
    public void init() {
        Stripe.apiKey = secretKey;
    }

    public PaymentIntent createPaymentIntent(Double amount) {
        try {
            long amountInSmallestUnit = Math.round(amount * 100);
            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount(amountInSmallestUnit)
                    .setCurrency(currency)
                    .setAutomaticPaymentMethods(
                            PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                    .setEnabled(true)
                                    .build())
                    .build();
            return PaymentIntent.create(params);
        } catch (StripeException ex) {
            throw new BookNestException("Unable to create Stripe payment intent: " + ex.getMessage());
        }
    }

    public PaymentIntent getPaymentIntent(String paymentIntentId) {
        try {
            return PaymentIntent.retrieve(paymentIntentId);
        } catch (StripeException ex) {
            throw new BookNestException("Unable to verify Stripe payment: " + ex.getMessage());
        }
    }
}
