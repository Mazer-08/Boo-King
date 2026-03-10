package com.bookmyshow.movieservice.service;

import com.bookmyshow.movieservice.entity.Movie;
import com.bookmyshow.movieservice.entity.Show;
import com.bookmyshow.movieservice.entity.ShowSeat;
import com.bookmyshow.movieservice.repository.MovieRepository;
import com.bookmyshow.movieservice.repository.ShowRepository;
import com.bookmyshow.movieservice.repository.ShowSeatRepository;
import com.bookmyshow.movieservice.service.pricing.PricingStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * MovieService — SRP: manages movie CRUD and caching.
 *
 * SOLID - SRP demonstrated:
 *   MovieService: movie data only
 *   ShowService: show scheduling only
 *   SeatAvailabilityService: seat status only
 *   Each class has exactly ONE reason to change.
 *
 * @Cacheable("movies"):
 *   Spring AOP creates a PROXY around this class.
 *   When getMovies() is called:
 *   1. Proxy checks if result for this key is in cache
 *   2. Cache HIT → return cached result (DB skipped entirely!)
 *   3. Cache MISS → execute method body → store result in cache → return
 *
 *   Here we use Spring's simple ConcurrentHashMap cache (no Redis needed for local dev).
 *   In production, swap to Redis by adding spring-boot-starter-data-redis.
 *
 * SOLID - ISP:
 *   ReadableMovieService would expose only: getMovies(), getMovie(), getShows()
 *   WritableMovieService would expose: addMovie(), etc.
 *   Admin implements both. Regular users only need ReadableMovieService.
 *   (Kept as single class here for simplicity, but interface split is documented.)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final List<PricingStrategy> pricingStrategies;

    // Map seat type string to strategy — built once at startup
    // DIP: we depend on PricingStrategy interface, Spring injects all implementations
    private Map<String, PricingStrategy> pricingStrategyMap;

    @jakarta.annotation.PostConstruct
    public void init() {
        pricingStrategyMap = pricingStrategies.stream()
                .collect(Collectors.toMap(PricingStrategy::getSeatType, Function.identity()));
    }

    /**
     * @Cacheable: If "movies" cache contains this key, return from cache.
     * Otherwise execute the method and store result.
     */
    @Cacheable(value = "movies", key = "#pageable.pageNumber + '-' + #pageable.pageSize")
    public Page<Movie> getMovies(Pageable pageable) {
        log.info("Cache MISS — fetching movies from database");
        return movieRepository.findAllByOrderByReleaseDateDesc(pageable);
    }

    public Movie getMovie(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Movie not found: " + id));
    }

    public List<Show> getShowsForMovie(Long movieId) {
        return showRepository.findUpcomingShowsByMovie(movieId, LocalDateTime.now());
    }

    /**
     * @CacheEvict: when a new movie is added, clear the movie listing cache.
     * WHY? The cache has stale data (missing the new movie). We must invalidate it.
     * allEntries=true: clear ALL pages from cache (since page 1 now has different results).
     */
    @CacheEvict(value = "movies", allEntries = true)
    public Movie addMovie(Movie movie) {
        log.info("Adding movie: {} — evicting movies cache", movie.getTitle());
        return movieRepository.save(movie);
    }

    public List<ShowSeat> getSeatLayout(Long showId) {
        return showSeatRepository.findByShowId(showId);
    }

    public double calculatePrice(String seatType, double basePrice) {
        PricingStrategy strategy = pricingStrategyMap.getOrDefault(seatType,
                pricingStrategyMap.get("REGULAR"));
        return strategy.calculatePrice(basePrice);
    }
}
