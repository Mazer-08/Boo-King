package com.bookmyshow.movieservice.repository;

import com.bookmyshow.movieservice.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ShowRepository extends JpaRepository<Show, Long> {

    // JPQL (not SQL): operates on entity names and field names, not table/column names
    // JOIN FETCH: forces eager loading of movie and screen to avoid N+1 queries
    @Query("SELECT s FROM Show s JOIN FETCH s.movie JOIN FETCH s.screen " +
           "WHERE s.movie.id = :movieId AND s.startTime > :now ORDER BY s.startTime")
    List<Show> findUpcomingShowsByMovie(@Param("movieId") Long movieId,
                                        @Param("now") LocalDateTime now);
}
