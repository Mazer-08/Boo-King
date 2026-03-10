package com.bookmyshow.movieservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * CHECKPOINT: What you should understand after Phase 2
 * - Concept 1: JPA Relationships — @ManyToOne creates a FK column in the table.
 *   @OneToMany is the inverse side. Fetch type LAZY vs EAGER matters for N+1 queries.
 *   N+1: fetching 100 movies + 100 separate queries for each movie's shows = N+1 problem.
 * - Concept 2: Factory Pattern — SeatFactory.create(SeatType.VIP) returns VIPSeat.
 *   Adding a new seat type = add ONE new class. The factory's switch never changes.
 *   This is the Open/Closed Principle from SOLID.
 * - Concept 3: Strategy Pattern — PricingStrategy. At runtime, Spring injects the
 *   correct strategy based on seat type. ShowService has NO if/else on type.
 * - Concept 4: @Scheduled runs the seat-unlock task every 60 seconds on a background thread.
 *   This auto-releases seats that were locked but never confirmed (user closed browser etc.)
 * - Try this: Call GET /api/movies twice. Check what SQL is logged. Notice the second
 *   call hits cache (no SQL logged) — that's @Cacheable working.
 */
@SpringBootApplication
@EnableCaching    // enables @Cacheable, @CacheEvict annotations
@EnableScheduling // enables @Scheduled annotations
public class MovieServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MovieServiceApplication.class, args);
    }
}
