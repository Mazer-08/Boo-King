package com.bookmyshow.bookingservice.entity.enums;

public enum BookingStatus {
    PENDING,    // seats locked, awaiting payment
    CONFIRMED,  // payment successful
    CANCELLED,  // cancelled by user or system
    FAILED      // payment failed
}
