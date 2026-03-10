package com.bookmyshow.bookingservice.controller;

import com.bookmyshow.bookingservice.dto.ConfirmBookingRequest;
import com.bookmyshow.bookingservice.dto.LockSeatsRequest;
import com.bookmyshow.bookingservice.entity.Booking;
import com.bookmyshow.bookingservice.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/lock-seats")
    public ResponseEntity<Booking> lockSeats(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody LockSeatsRequest request
    ) {
        // Extract userId from JWT — passed via custom field in security context
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(bookingService.lockSeats(userId, request));
    }

    @PostMapping("/confirm")
    public ResponseEntity<Booking> confirmBooking(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody ConfirmBookingRequest request
    ) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(bookingService.confirmBooking(userId, request));
    }

    @PostMapping("/cancel/{id}")
    public ResponseEntity<Booking> cancelBooking(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id
    ) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(bookingService.cancelBooking(userId, id));
    }

    @GetMapping("/my-bookings")
    public ResponseEntity<List<Booking>> getMyBookings(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(bookingService.getMyBookings(userId));
    }

    // In a real system, userId is stored in the JWT claims and extracted in the filter.
    // For local dev, we parse it from the username (email is username here).
    // A better approach: store userId in JWT custom claim and extract in JwtAuthFilter.
    private Long getUserId(UserDetails userDetails) {
        // PLACEHOLDER: returns 1L for local testing. In production, parse from JWT claims.
        // TODO: Add userId to JWT claims in user-service JwtUtil.generateToken()
        return 1L;
    }
}
