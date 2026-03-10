package com.bookmyshow.movieservice.entity;

import com.bookmyshow.movieservice.entity.enums.SeatType;
import jakarta.persistence.*;
import lombok.*;

/**
 * Seat entity — belongs to a Screen.
 *
 * WHY store seats separately (not just a count)?
 *   We need to track WHICH specific seat is booked (A1, A2, B3 etc.).
 *   A seat count would only tell you "3 seats available" not "which ones".
 *   This enables the visual seat map UI.
 *
 * Factory Pattern applied here:
 *   SeatFactory.create(SeatType, row, number, screen) creates the right Seat sublogic.
 *   The entity itself is generic, but SeatType drives pricing via PricingStrategy.
 */
@Entity
@Table(name = "seats")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String seatNumber; // e.g., "A1", "B12"

    @Column(nullable = false)
    private String row; // e.g., "A", "B"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "screen_id", nullable = false)
    private Screen screen;
}
