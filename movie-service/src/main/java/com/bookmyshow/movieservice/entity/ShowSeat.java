package com.bookmyshow.movieservice.entity;

import com.bookmyshow.movieservice.entity.enums.SeatStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * ShowSeat — a RICH join entity between Show and Seat.
 *
 * WHY a separate entity instead of just a join table?
 *   A simple @ManyToMany join table only stores (show_id, seat_id).
 *   We need MORE data PER seat PER show:
 *     - status: AVAILABLE / LOCKED / BOOKED
 *     - lockedByUserId: who has the temporary lock
 *     - lockedUntil: when the lock expires (10 min)
 *
 *   This is the "Richer Association" pattern — when a join needs its own data,
 *   it becomes a full entity.
 *
 * THIS IS THE MOST IMPORTANT TABLE in the system.
 *   It is what the concurrent seat booking problem revolves around.
 *   All three locking strategies (Pessimistic Lock, @Transactional, Redis)
 *   operate on rows in this table.
 */
@Entity
@Table(name = "show_seats")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShowSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "show_id", nullable = false)
    private Show show;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private SeatStatus status = SeatStatus.AVAILABLE;

    private Long lockedByUserId;

    private LocalDateTime lockedUntil;
}
