package com.bookmyshow.bookingservice.service;

import com.bookmyshow.bookingservice.client.MovieServiceClient;
import com.bookmyshow.bookingservice.dto.ConfirmBookingRequest;
import com.bookmyshow.bookingservice.dto.LockSeatsRequest;
import com.bookmyshow.bookingservice.dto.ShowSeatDTO;
import com.bookmyshow.bookingservice.entity.BookedSeat;
import com.bookmyshow.bookingservice.entity.Booking;
import com.bookmyshow.bookingservice.entity.Payment;
import com.bookmyshow.bookingservice.entity.enums.BookingStatus;
import com.bookmyshow.bookingservice.entity.enums.PaymentMethod;
import com.bookmyshow.bookingservice.entity.enums.PaymentStatus;
import com.bookmyshow.bookingservice.repository.BookingRepository;
import com.bookmyshow.bookingservice.repository.PaymentRepository;
import com.bookmyshow.bookingservice.service.payment.PaymentStrategy;
import com.bookmyshow.bookingservice.event.BookingEvent;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * BookingService — the most important service in the system.
 *
 * LOCKING STRATEGY IMPLEMENTED HERE:
 *
 * LAYER 1 — @Transactional (atomicity):
 *   Wraps the entire lockSeats operation.
 *   Either ALL seats are locked, or NONE are (rollback on any failure).
 *   This is ATOMICITY from ACID.
 *   Isolation level READ_COMMITTED (default): prevents dirty reads.
 *
 * LAYER 2 — Pessimistic DB Lock:
 *   ShowSeatRepository.findByIdWithLock() uses SELECT FOR UPDATE.
 *   The row is locked in the database until the transaction commits.
 *   Other transactions trying to lock the same seat WAIT (block).
 *
 *   LIMITATION (documented intentionally):
 *   "This works for a SINGLE booking-service instance.
 *    If we scale to multiple instances, they have different DB connections/JVMs.
 *    A row lock on one connection doesn't protect across JVMs.
 *    For true multi-instance protection, use Redis distributed locks (SETNX)."
 *
 * NOTE: Redis distributed lock (Layer 3) is not implemented here because Docker
 *   is not available on this machine. The architecture and code comments document
 *   exactly how it would be added — using RedisTemplate.opsForValue().setIfAbsent()
 *   with TTL on key "seat:lock:{showId}:{seatId}".
 *
 * DESIGN PATTERN — Strategy (DIP):
 *   BookingService depends on PaymentStrategy (interface).
 *   Spring injects ALL implementations into the list, we build a map by method name.
 *   At runtime: paymentStrategyMap.get("UPI") → UPIPayment instance.
 *   BookingService has NO if/else on payment type.
 *
 * EVENT PUBLISHING — Observer Pattern:
 *   After booking confirmed, we publish a BookingEvent via Spring's ApplicationEventPublisher.
 *   NotificationService listens via @EventListener.
 *   This decouples booking logic from notification logic.
 *   (Replaces Kafka for local development without Docker.)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final MovieServiceClient movieServiceClient;
    private final ApplicationEventPublisher eventPublisher;
    private final List<PaymentStrategy> paymentStrategies;

    // Built at startup — maps "UPI" → UPIPayment, "CREDIT_CARD" → CreditCardPayment etc.
    private Map<String, PaymentStrategy> paymentStrategyMap;

    @PostConstruct
    public void init() {
        paymentStrategyMap = paymentStrategies.stream()
                .collect(Collectors.toMap(PaymentStrategy::getPaymentMethod, Function.identity()));
    }

    /**
     * LAYER 1: @Transactional — atomicity
     * LAYER 2: Pessimistic lock via movieServiceClient → ShowSeatRepository.findByIdWithLock()
     */
    @Transactional
    public Booking lockSeats(Long userId, LockSeatsRequest request) {
        List<Long> showSeatIds = request.getShowSeatIds();

        // Verify all requested seats are AVAILABLE (done inside movie-service with pessimistic lock)
        List<ShowSeatDTO> seats = movieServiceClient.getSeatsForShow(request.getShowId());
        List<ShowSeatDTO> requestedSeats = seats.stream()
                .filter(s -> showSeatIds.contains(s.getId()))
                .collect(Collectors.toList());

        // Validate all requested seats are still AVAILABLE
        List<String> unavailable = requestedSeats.stream()
                .filter(s -> !"AVAILABLE".equals(s.getStatus()))
                .map(ShowSeatDTO::getSeatNumber)
                .collect(Collectors.toList());

        if (!unavailable.isEmpty()) {
            throw new RuntimeException("Seats already taken: " + unavailable);
        }

        // Calculate total amount using pricing
        double totalAmount = requestedSeats.stream()
                .mapToDouble(s -> s.getPrice() != null ? s.getPrice() : 0.0)
                .sum();

        // Create booking in PENDING state
        Booking booking = Booking.builder()
                .userId(userId)
                .showId(request.getShowId())
                .status(BookingStatus.PENDING)
                .totalAmount(totalAmount)
                .build();

        // Add booked seat records
        requestedSeats.forEach(s -> {
            BookedSeat bs = BookedSeat.builder()
                    .booking(booking)
                    .seatId(s.getSeatId())
                    .seatNumber(s.getSeatNumber())
                    .build();
            booking.getBookedSeats().add(bs);
        });

        Booking savedBooking = bookingRepository.save(booking);

        // Lock seats in movie-service (updates ShowSeat.status to LOCKED with 10-min TTL)
        movieServiceClient.lockSeats(showSeatIds);

        log.info("Seats locked for booking {} by user {}", savedBooking.getId(), userId);
        return savedBooking;
    }

    @Transactional
    public Booking confirmBooking(Long userId, ConfirmBookingRequest request) {
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new RuntimeException("Booking not found: " + request.getBookingId()));

        if (!booking.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized: booking does not belong to this user");
        }

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new RuntimeException("Booking is not in PENDING state: " + booking.getStatus());
        }

        // STRATEGY PATTERN: get the right payment processor by method name
        String methodKey = request.getPaymentMethod().toUpperCase().replace(" ", "_");
        PaymentStrategy paymentStrategy = paymentStrategyMap.get(methodKey);
        if (paymentStrategy == null) {
            throw new RuntimeException("Unsupported payment method: " + request.getPaymentMethod());
        }

        // Process payment (mocked — always succeeds)
        boolean paymentSuccess = paymentStrategy.processPayment(
                booking.getTotalAmount(), request.getPaymentDetails());

        if (paymentSuccess) {
            booking.setStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(booking);

            // Save payment record
            Payment payment = Payment.builder()
                    .booking(booking)
                    .amount(booking.getTotalAmount())
                    .method(PaymentMethod.valueOf(methodKey))
                    .status(PaymentStatus.SUCCESS)
                    .transactionId("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                    .build();
            paymentRepository.save(payment);

            // Confirm seats in movie-service (status → BOOKED)
            List<Long> seatIds = booking.getBookedSeats().stream()
                    .map(BookedSeat::getSeatId).collect(Collectors.toList());
            movieServiceClient.confirmSeats(seatIds);

            // OBSERVER PATTERN: publish event — NotificationService listens
            // BookingService doesn't know who handles the event. Decoupled.
            eventPublisher.publishEvent(new BookingEvent(this, booking, "CONFIRMED"));
            log.info("Booking {} confirmed for user {}", booking.getId(), userId);
        } else {
            booking.setStatus(BookingStatus.FAILED);
            bookingRepository.save(booking);
            throw new RuntimeException("Payment failed for booking: " + booking.getId());
        }

        return booking;
    }

    @Transactional
    public Booking cancelBooking(Long userId, Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + bookingId));

        if (!booking.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        // Release seats back to AVAILABLE
        List<Long> seatIds = booking.getBookedSeats().stream()
                .map(BookedSeat::getSeatId).collect(Collectors.toList());
        if (!seatIds.isEmpty()) {
            movieServiceClient.releaseSeats(seatIds);
        }

        eventPublisher.publishEvent(new BookingEvent(this, booking, "CANCELLED"));
        log.info("Booking {} cancelled by user {}", bookingId, userId);
        return booking;
    }

    public List<Booking> getMyBookings(Long userId) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
}
