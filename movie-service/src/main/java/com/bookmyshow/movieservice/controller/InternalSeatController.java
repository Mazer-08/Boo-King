package com.bookmyshow.movieservice.controller;

import com.bookmyshow.movieservice.entity.ShowSeat;
import com.bookmyshow.movieservice.entity.enums.SeatStatus;
import com.bookmyshow.movieservice.repository.ShowSeatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * InternalSeatController — internal API endpoints called by booking-service via Feign.
 *
 * WHY /api/internal/?
 *   These endpoints are NOT meant for the public or the React frontend.
 *   They are called ONLY by booking-service (service-to-service communication).
 *   In production, these would be behind a private network with service authentication.
 *   For local development: path prefix signals intent. SecurityConfig allows it without JWT.
 *
 * SEAT STATE MACHINE:
 *   AVAILABLE → LOCKED (user selects seats, 10-minute timer starts)
 *   LOCKED → BOOKED (payment confirmed)
 *   LOCKED → AVAILABLE (timer expired OR user cancelled — via SeatLockScheduler)
 *   BOOKED → stays BOOKED forever
 */
@Slf4j
@RestController
@RequestMapping("/api/internal/seats")
@RequiredArgsConstructor
public class InternalSeatController {

    private final ShowSeatRepository showSeatRepository;

    /**
     * LAYER 2 — Pessimistic Locking: findByIdWithLock() uses SELECT FOR UPDATE.
     * This ensures only ONE request at a time can modify each seat within one DB connection.
     */
    @PostMapping("/lock")
    @Transactional
    public ResponseEntity<?> lockSeats(@RequestBody List<Long> showSeatIds) {
        LocalDateTime lockExpiry = LocalDateTime.now().plusMinutes(10);

        for (Long id : showSeatIds) {
            // SELECT FOR UPDATE — blocks concurrent lock attempts on same seat
            ShowSeat seat = showSeatRepository.findByIdWithLock(id)
                    .orElseThrow(() -> new RuntimeException("ShowSeat not found: " + id));

            if (seat.getStatus() != SeatStatus.AVAILABLE) {
                throw new RuntimeException("Seat " + id + " is no longer available: " + seat.getStatus());
            }

            seat.setStatus(SeatStatus.LOCKED);
            seat.setLockedUntil(lockExpiry);
            showSeatRepository.save(seat);
            log.debug("Seat {} locked until {}", id, lockExpiry);
        }

        return ResponseEntity.ok().build();
    }

    @PutMapping("/book")
    @Transactional
    public ResponseEntity<?> confirmSeats(@RequestBody List<Long> showSeatIds) {
        for (Long id : showSeatIds) {
            showSeatRepository.findById(id).ifPresent(seat -> {
                seat.setStatus(SeatStatus.BOOKED);
                seat.setLockedUntil(null);
                showSeatRepository.save(seat);
            });
        }
        log.info("Confirmed {} seats as BOOKED", showSeatIds.size());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/release")
    @Transactional
    public ResponseEntity<?> releaseSeats(@RequestBody List<Long> showSeatIds) {
        for (Long id : showSeatIds) {
            showSeatRepository.findById(id).ifPresent(seat -> {
                if (seat.getStatus() == SeatStatus.LOCKED) {
                    seat.setStatus(SeatStatus.AVAILABLE);
                    seat.setLockedUntil(null);
                    seat.setLockedByUserId(null);
                    showSeatRepository.save(seat);
                }
            });
        }
        log.info("Released {} seats back to AVAILABLE", showSeatIds.size());
        return ResponseEntity.ok().build();
    }
}
