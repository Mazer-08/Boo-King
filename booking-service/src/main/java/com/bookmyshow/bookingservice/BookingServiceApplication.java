package com.bookmyshow.bookingservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * CHECKPOINT: What you should understand after Phase 3
 * - Concept 1: THREE locking layers in BookingService.lockSeats():
 *     Layer 1: @Transactional — atomicity. ALL seats locked or NONE.
 *     Layer 2: Pessimistic DB lock — SELECT FOR UPDATE prevents concurrent modification.
 *     Both work within ONE database. Multi-instance needs distributed locking (Redis, when available).
 * - Concept 2: Strategy Pattern for payments. BookingService calls:
 *     paymentStrategy.processPayment(amount, details)
 *   It doesn't know if it's UPI, Card, or Net Banking. New payment method = new class only.
 * - Concept 3: Template Method in BasePaymentProcessor.
 *     processPayment() is FINAL: validate → execute → postProcess.
 *     Subclasses override only executePayment(). The skeleton is fixed.
 * - Concept 4: OpenFeign — calling movie-service like a local method:
 *     movieServiceClient.getSeatLayout(showId)
 *   Feign generates the HTTP client from the interface definition at startup.
 * - Try this: Start two instances of booking-service. Hit both simultaneously with
 *   the same seat lock request. Observe which one gets the DB lock and which waits.
 */
@SpringBootApplication
@EnableFeignClients
public class BookingServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(BookingServiceApplication.class, args);
    }
}
