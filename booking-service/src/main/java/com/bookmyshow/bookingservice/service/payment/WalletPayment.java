package com.bookmyshow.bookingservice.service.payment;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Slf4j
@Component
public class WalletPayment extends BasePaymentProcessor {
    @Override
    protected boolean executePayment(double amount, String details) {
        log.info("Processing Wallet payment. Txn: WL-{}", UUID.randomUUID().toString().substring(0,8).toUpperCase());
        return true;
    }
    @Override
    public String getPaymentMethod() { return "WALLET"; }
}
