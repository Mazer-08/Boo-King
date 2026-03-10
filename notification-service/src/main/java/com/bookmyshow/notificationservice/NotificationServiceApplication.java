package com.bookmyshow.notificationservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CHECKPOINT: What you should understand after Phase 4
 * - Concept 1: Observer Pattern (distributed vs local).
 *   Local: Spring ApplicationEventPublisher → @EventListener.
 *   Distributed (Kafka): KafkaTemplate.send() → @KafkaListener.
 *   Same pattern, different transport. BookingService never changes in either case.
 * - Concept 2: @Async on NotificationService methods makes them run on a separate thread.
 *   This means the HTTP response to the user returns immediately — notifications are fire-and-forget.
 * - Concept 3: API Gateway is the single entry point. Rate limiting, CORS, and JWT validation
 *   happen ONCE at the gateway rather than in every service.
 * - Try this: Add a Thread.sleep(3000) inside NotificationService.sendConfirmation().
 *   Without @Async: booking API blocks for 3 seconds.
 *   With @Async: booking API returns immediately, notification runs in background.
 */
@SpringBootApplication
public class NotificationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
