package com.bookmyshow.notificationservice.listener;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BookingEventPayload {
    private Long bookingId;
    private Long userId;
    private String userEmail;
    private String eventType;
    private Double totalAmount;
}
