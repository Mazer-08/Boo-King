package com.bookmyshow.movieservice.service.pricing;

import org.springframework.stereotype.Component;

@Component
public class VIPPricingStrategy implements PricingStrategy {
    @Override
    public double calculatePrice(double basePrice) {
        return basePrice * 2.0; // double price for VIP
    }

    @Override
    public String getSeatType() { return "VIP"; }
}
