package com.bookmyshow.bookingservice.client;

import com.bookmyshow.bookingservice.dto.ShowSeatDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * MovieServiceClient — OpenFeign declarative HTTP client.
 *
 * HOW OPENFEIGN WORKS:
 *   You define an interface. Feign generates the HTTP implementation at startup.
 *   Calling movieServiceClient.getSeatsForShow(showId) becomes:
 *     GET http://localhost:8082/api/shows/{showId}/seats
 *   — just like calling a local method, but it's actually an HTTP call.
 *
 * WHY Feign over RestTemplate?
 *   - RestTemplate: verbose, manual URL building, manual error handling
 *   - Feign: declarative, clean, auto-handles serialization, integrates with circuit breakers
 *
 * @FeignClient(name): the service name (used if service discovery is configured)
 *   url: falls back to direct URL for local development without Eureka.
 */
@FeignClient(name = "movie-service", url = "${movie.service.url:http://localhost:8082}")
public interface MovieServiceClient {

    @GetMapping("/api/shows/{showId}/seats")
    List<ShowSeatDTO> getSeatsForShow(@PathVariable Long showId);

    @PutMapping("/api/internal/seats/lock")
    void lockSeats(@RequestBody List<Long> showSeatIds);

    @PutMapping("/api/internal/seats/book")
    void confirmSeats(@RequestBody List<Long> showSeatIds);

    @PutMapping("/api/internal/seats/release")
    void releaseSeats(@RequestBody List<Long> showSeatIds);
}
