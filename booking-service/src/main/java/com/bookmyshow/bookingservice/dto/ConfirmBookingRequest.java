package com.bookmyshow.bookingservice.dto;

import lombok.Data;

@Data
public class ConfirmBookingRequest {
    private Long bookingId;
    private String paymentMethod; // UPI, CREDIT_CARD, NET_BANKING, WALLET
    private String paymentDetails; // e.g., UPI ID or card last 4 digits
}
