package com.bookmyshow.notificationservice.service;

import com.bookmyshow.notificationservice.listener.BookingEventPayload;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * NotificationService — sends mocked email/SMS notifications.
 *
 * In production, integrate:
 * - Email: Spring Mail (JavaMailSender) with SMTP / AWS SES
 * - SMS: Twilio API / AWS SNS
 *
 * Here we mock by logging. The log statements represent the notifications.
 * @Async: runs on a separate thread. Does NOT block the booking API response.
 */
@Slf4j
@Service
public class NotificationService {

    @Async
    public void sendBookingConfirmation(BookingEventPayload event) {
        // MOCKED: In production, send actual email/SMS here
        log.info("=================================================");
        log.info("📧 EMAIL NOTIFICATION — Booking Confirmed!");
        log.info("   To: {}", event.getUserEmail());
        log.info("   Booking ID: {}", event.getBookingId());
        log.info("   Amount Paid: ₹{}", event.getTotalAmount());
        log.info("   Your tickets are confirmed! Enjoy the show. 🎬");
        log.info("=================================================");
    }

    @Async
    public void sendBookingCancellation(BookingEventPayload event) {
        log.info("=================================================");
        log.info("📧 EMAIL NOTIFICATION — Booking Cancelled");
        log.info("   To: {}", event.getUserEmail());
        log.info("   Booking ID: {} has been cancelled.", event.getBookingId());
        log.info("   Refund will be processed in 5-7 business days.");
        log.info("=================================================");
    }
}
