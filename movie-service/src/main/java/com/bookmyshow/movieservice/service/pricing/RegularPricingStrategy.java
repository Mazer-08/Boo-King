package com.bookmyshow.movieservice.service.pricing;

import org.springframework.stereotype.Component;

@Component
public class RegularPricingStrategy implements PricingStrategy {
    @Override
    public double calculatePrice(double basePrice) {
        return basePrice * 1.0; // no multiplier for regular seats
    }

    @Override
    public String getSeatType() { return "REGULAR"; }
}
