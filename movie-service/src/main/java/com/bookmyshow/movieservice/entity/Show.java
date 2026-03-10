package com.bookmyshow.movieservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Show entity — a specific screening of a Movie at a Screen at a time.
 * This is the junction of Movie + Screen + time.
 *
 * RELATIONSHIP NOTE:
 *   Show has @ManyToOne to both Movie and Screen.
 *   This means one Movie can have many Shows (different theatres/times).
 *   One Screen can host many Shows (different movies/times).
 */
@Entity
@Table(name = "shows")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Show {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "screen_id", nullable = false)
    private Screen screen;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    private Double price; // base price — actual price calculated via PricingStrategy
}
