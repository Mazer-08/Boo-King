package com.bookmyshow.bookingservice.event;

import com.bookmyshow.bookingservice.entity.Booking;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * BookingEvent — Spring Application Event.
 *
 * OBSERVER PATTERN (local version of Kafka):
 *   BookingService (Subject/Publisher): publishes this event.
 *     → eventPublisher.publishEvent(new BookingEvent(...))
 *   NotificationService (Observer/Listener): handles it.
 *     → @EventListener on a method
 *
 *   BookingService has ZERO knowledge of NotificationService.
 *   Adding a new observer (e.g., analytics, email) = new @EventListener only.
 *   BookingService never changes.
 *
 *   In production with Docker+Kafka:
 *   BookingService → kafkaTemplate.send("booking.confirmed", event)
 *   NotificationService → @KafkaListener(topics = "booking.confirmed")
 *   Same Observer Pattern, but distributed across JVMs and networks.
 */
@Getter
public class BookingEvent extends ApplicationEvent {

    private final Booking booking;
    private final String eventType; // "CONFIRMED" or "CANCELLED"

    public BookingEvent(Object source, Booking booking, String eventType) {
        super(source);
        this.booking = booking;
        this.eventType = eventType;
    }
}
