package com.bookmyshow.notificationservice.listener;

import com.bookmyshow.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;


/**
 * BookingEventListener — the Observer in the Observer Pattern.
 *
 * Spring's @EventListener handles events published via ApplicationEventPublisher.
 * This is the local (non-Kafka) version of @KafkaListener.
 *
 * NOTE: This listener is in notification-service but in local development it
 * runs in the SAME JVM as booking-service (they share the Spring context if
 * deployed together). In production with microservices on Docker, this would be
 * a separate service consuming from a Kafka topic.
 *
 * For the purposes of learning, this demonstrates the SAME Observer pattern —
 * the booking-service publishes an event and has zero knowledge of who handles it.
 *
 * @Async: handles the event on a separate thread pool.
 * The HTTP response to the user is NOT delayed by notification processing.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BookingEventListener {

    private final NotificationService notificationService;

    /**
     * Equivalent to:
     * @KafkaListener(topics = "booking.confirmed", groupId = "notification-group")
     */
    @EventListener
    @Async
    public void handleBookingEvent(BookingEventPayload event) {
        log.info("NotificationService received event: {} for booking: {}",
                event.getEventType(), event.getBookingId());

        if ("CONFIRMED".equals(event.getEventType())) {
            notificationService.sendBookingConfirmation(event);
        } else if ("CANCELLED".equals(event.getEventType())) {
            notificationService.sendBookingCancellation(event);
        }
    }
}
