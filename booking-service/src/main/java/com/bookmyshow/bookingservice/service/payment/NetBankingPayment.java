package com.bookmyshow.bookingservice.service.payment;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Slf4j
@Component
public class NetBankingPayment extends BasePaymentProcessor {
    @Override
    protected boolean executePayment(double amount, String details) {
        log.info("Processing Net Banking payment. Txn: NB-{}", UUID.randomUUID().toString().substring(0,8).toUpperCase());
        return true;
    }
    @Override
    public String getPaymentMethod() { return "NET_BANKING"; }
}
