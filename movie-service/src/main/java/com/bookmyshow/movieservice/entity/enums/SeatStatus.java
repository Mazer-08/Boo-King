package com.bookmyshow.movieservice.entity.enums;

public enum SeatStatus {
    AVAILABLE,
    LOCKED,   // Temporary hold — expires after 10 minutes
    BOOKED    // Permanent — payment confirmed
}
