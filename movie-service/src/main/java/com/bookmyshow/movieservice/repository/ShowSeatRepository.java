package com.bookmyshow.movieservice.repository;

import com.bookmyshow.movieservice.entity.ShowSeat;
import com.bookmyshow.movieservice.entity.enums.SeatStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {

    List<ShowSeat> findByShowId(Long showId);

    /**
     * LAYER 1 — Pessimistic Lock: SELECT ... FOR UPDATE
     *
     * @Lock(PESSIMISTIC_WRITE): Spring Data JPA appends "FOR UPDATE" to the SQL.
     * The DB row is locked until the transaction commits. Other transactions trying
     * to lock the same row will WAIT (block).
     *
     * Limitation: Works only within ONE database connection.
     * If we run 2 instances of booking-service, they have 2 DB connections.
     * A lock on connection 1 does NOT block connection 2's lock attempt on another instance.
     * This is why we need Redis distributed locking for multi-instance deployments.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ss FROM ShowSeat ss WHERE ss.id = :id")
    Optional<ShowSeat> findByIdWithLock(@Param("id") Long id);

    /**
     * Auto-release expired locks: UPDATE show_seats SET status=AVAILABLE
     * WHERE status=LOCKED AND lockedUntil < now
     * Called by @Scheduled task every 60 seconds.
     */
    @Modifying
    @Query("UPDATE ShowSeat ss SET ss.status = 'AVAILABLE', ss.lockedByUserId = null, " +
           "ss.lockedUntil = null WHERE ss.status = 'LOCKED' AND ss.lockedUntil < :now")
    int releaseExpiredLocks(@Param("now") LocalDateTime now);

    List<ShowSeat> findByShowIdAndStatus(Long showId, SeatStatus status);
}
