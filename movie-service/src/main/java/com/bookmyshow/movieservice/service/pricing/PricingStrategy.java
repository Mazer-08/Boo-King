package com.bookmyshow.movieservice.service.pricing;

/**
 * PricingStrategy Interface — the Strategy Pattern.
 *
 * STRATEGY PATTERN:
 *   Intent: Define a family of algorithms, encapsulate each, and make them interchangeable.
 *   The strategy makes the algorithm vary independently from clients that use it.
 *
 *   Problem it solves:
 *   Without Strategy:
 *     if (seatType == REGULAR) price = basePrice * 1.0;
 *     else if (seatType == PREMIUM) price = basePrice * 1.5;
 *     else if (seatType == VIP) price = basePrice * 2.0;
 *   → Every time you add a seat type, you modify this code = violates OCP.
 *
 *   With Strategy:
 *     PricingStrategy strategy = pricingStrategyFactory.get(seatType);
 *     price = strategy.calculatePrice(basePrice);
 *   → Add a new seat type = add ONE new class only. ShowService never changes.
 *
 * SOLID - DIP:
 *   ShowService depends on PricingStrategy (interface), not RegularPricingStrategy (concrete).
 *   Spring injects the correct implementation at runtime via @Autowired.
 *   High-level module (ShowService) does NOT depend on low-level module (RegularPricingStrategy).
 */
public interface PricingStrategy {
    double calculatePrice(double basePrice);
    String getSeatType();
}
