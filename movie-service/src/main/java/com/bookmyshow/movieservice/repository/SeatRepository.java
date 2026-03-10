package com.bookmyshow.movieservice.repository;

import com.bookmyshow.movieservice.entity.Seat;
import com.bookmyshow.movieservice.entity.enums.SeatType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByScreenId(Long screenId);
    List<Seat> findByScreenIdAndType(Long screenId, SeatType type);
}
