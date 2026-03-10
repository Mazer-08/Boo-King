package com.bookmyshow.bookingservice.service.payment;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
public class CreditCardPayment extends BasePaymentProcessor {

    @Override
    protected boolean executePayment(double amount, String details) {
        log.info("Processing Credit Card payment for details: {}", details);
        String txnId = "CC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        log.info("Credit Card Transaction ID: {}", txnId);
        return true;
    }

    @Override
    public String getPaymentMethod() { return "CREDIT_CARD"; }
}
