package com.bookmyshow.movieservice.entity.enums;

/**
 * SeatType ENUM — the foundation for both Factory and Strategy patterns.
 *
 * Factory Pattern: SeatFactory uses this to create the right seat subtype.
 * Strategy Pattern: PricingStrategy implementations are selected based on this type.
 *
 * Adding a new type (e.g., RECLINER)?
 * 1. Add RECLINER here
 * 2. Create ReclinesPricingStrategy implements PricingStrategy
 * 3. Add to SeatFactory
 * NO existing code changes → Open/Closed Principle!
 */
public enum SeatType {
    REGULAR,
    PREMIUM,
    VIP
}
