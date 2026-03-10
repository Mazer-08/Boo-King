package com.bookmyshow.movieservice.controller;

import com.bookmyshow.movieservice.entity.Movie;
import com.bookmyshow.movieservice.entity.Show;
import com.bookmyshow.movieservice.entity.ShowSeat;
import com.bookmyshow.movieservice.entity.Theatre;
import com.bookmyshow.movieservice.repository.ShowRepository;
import com.bookmyshow.movieservice.repository.TheatreRepository;
import com.bookmyshow.movieservice.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * MovieController — HTTP layer for movie and show endpoints.
 *
 * @PreAuthorize("hasRole('ADMIN')"): only users with ROLE_ADMIN in their JWT
 *   can call the POST endpoints. This delegates authorization to Spring Security's
 *   method-level security (enabled by @EnableMethodSecurity on SecurityConfig).
 */
@RestController
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;
    private final TheatreRepository theatreRepository;
    private final ShowRepository showRepository;

    @GetMapping("/api/movies")
    public ResponseEntity<Page<Movie>> getMovies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(movieService.getMovies(PageRequest.of(page, size)));
    }

    @GetMapping("/api/movies/{id}")
    public ResponseEntity<Movie> getMovie(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.getMovie(id));
    }

    @GetMapping("/api/movies/{id}/shows")
    public ResponseEntity<List<Show>> getShowsForMovie(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.getShowsForMovie(id));
    }

    @GetMapping("/api/shows/{showId}/seats")
    public ResponseEntity<List<ShowSeat>> getSeatLayout(@PathVariable Long showId) {
        return ResponseEntity.ok(movieService.getSeatLayout(showId));
    }

    @PostMapping("/api/movies")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Movie> addMovie(@RequestBody Movie movie) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movieService.addMovie(movie));
    }

    @PostMapping("/api/theatres")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Theatre> addTheatre(@RequestBody Theatre theatre) {
        return ResponseEntity.status(HttpStatus.CREATED).body(theatreRepository.save(theatre));
    }

    @PostMapping("/api/shows")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Show> addShow(@RequestBody Show show) {
        return ResponseEntity.status(HttpStatus.CREATED).body(showRepository.save(show));
    }
}
