package com.bookmyshow.movieservice.factory;

import com.bookmyshow.movieservice.entity.Screen;
import com.bookmyshow.movieservice.entity.Seat;
import com.bookmyshow.movieservice.entity.enums.SeatType;
import org.springframework.stereotype.Component;

/**
 * SeatFactory — the Factory Pattern.
 *
 * FACTORY PATTERN:
 *   Intent: Define an interface for creating objects, but let the factory decide
 *   which class to instantiate. Hides creation logic from the caller.
 *
 *   Problem it solves:
 *   Without Factory:
 *     if (type == VIP) seat = new VIPSeat(row, number, screen);  // caller knows all concrete types
 *     else if (type == PREMIUM) seat = new PremiumSeat(...)
 *   → Caller is coupled to concrete classes.
 *
 *   With Factory:
 *     seat = SeatFactory.create(SeatType.VIP, row, number, screen);
 *   → Caller only knows SeatFactory. Adding VIPSeat2 = change factory only.
 *
 * SOLID - OCP:
 *   Adding a new SeatType (RECLINER)?
 *   → Add 'case RECLINER:' here and a new pricing strategy = ZERO change to callers.
 *
 * Note: We use a single Seat entity (not subclasses) because JPA inheritance mapping
 *   adds complexity. The SeatType enum + PricingStrategy handles the behavior variation.
 */
@Component
public class SeatFactory {

    public Seat create(String row, int number, SeatType type, Screen screen) {
        String seatNumber = row + number;

        return switch (type) {
            case REGULAR -> Seat.builder()
                    .row(row).seatNumber(seatNumber)
                    .type(SeatType.REGULAR).screen(screen).build();
            case PREMIUM -> Seat.builder()
                    .row(row).seatNumber(seatNumber)
                    .type(SeatType.PREMIUM).screen(screen).build();
            case VIP -> Seat.builder()
                    .row(row).seatNumber(seatNumber)
                    .type(SeatType.VIP).screen(screen).build();
        };
        // No default needed — switch expression with enum is exhaustive.
        // If you add a new SeatType enum value without adding a case here, COMPILE ERROR.
        // That's better than a runtime bug!
    }
}
