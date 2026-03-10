package com.bookmyshow.bookingservice.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "booked_seats")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookedSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    private Long seatId;

    private String seatNumber;
}
