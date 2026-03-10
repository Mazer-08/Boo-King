package com.bookmyshow.bookingservice.service.payment;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
public class UPIPayment extends BasePaymentProcessor {

    @Override
    protected boolean executePayment(double amount, String details) {
        // MOCKED: In production, call UPI payment gateway API here
        log.info("Processing UPI payment for details: {}", details);
        String txnId = "UPI-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        log.info("UPI Transaction ID: {}", txnId);
        return true; // always succeeds in mock
    }

    @Override
    public String getPaymentMethod() { return "UPI"; }
}
