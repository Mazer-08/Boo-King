package com.bookmyshow.movieservice.service.pricing;

import org.springframework.stereotype.Component;

@Component
public class PremiumPricingStrategy implements PricingStrategy {
    @Override
    public double calculatePrice(double basePrice) {
        return basePrice * 1.5; // 50% premium
    }

    @Override
    public String getSeatType() { return "PREMIUM"; }
}
