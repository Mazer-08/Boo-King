package com.bookmyshow.movieservice.repository;

import com.bookmyshow.movieservice.entity.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    // Pageable: instead of SELECT * (all rows), generates SELECT * LIMIT ? OFFSET ?
    // Returns a Page<Movie> with total count metadata for pagination UI
    Page<Movie> findAllByOrderByReleaseDateDesc(Pageable pageable);
    Page<Movie> findByGenreIgnoreCase(String genre, Pageable pageable);
    Page<Movie> findByTitleContainingIgnoreCase(String title, Pageable pageable);
}
