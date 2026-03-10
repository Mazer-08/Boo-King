package com.bookmyshow.movieservice.scheduler;

import com.bookmyshow.movieservice.repository.ShowSeatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * SeatLockScheduler — automatically releases expired seat locks.
 *
 * WHY NEEDED?
 *   User locks seats (10-minute timer) → abandons browser (never confirms booking).
 *   Without this scheduler, those seats remain LOCKED forever.
 *   This scheduler runs every 60 seconds and releases any lock whose lockedUntil < now.
 *
 * @Scheduled(fixedRate = 60000):
 *   Runs every 60,000 milliseconds (60 seconds) on a Spring-managed background thread.
 *   Does NOT block the main request-handling thread pool.
 *   @EnableScheduling on the main class activates this.
 *
 * @Transactional:
 *   The UPDATE query modifies rows — needs a transaction.
 *   If the query fails midway, all changes are rolled back.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SeatLockScheduler {

    private final ShowSeatRepository showSeatRepository;

    @Scheduled(fixedRate = 60000) // every 60 seconds
    @Transactional
    public void releaseExpiredSeatLocks() {
        int released = showSeatRepository.releaseExpiredLocks(LocalDateTime.now());
        if (released > 0) {
            log.info("Released {} expired seat locks at {}", released, LocalDateTime.now());
        }
    }
}
