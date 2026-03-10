package com.bookmyshow.bookingservice.dto;

import lombok.Data;

@Data
public class ShowSeatDTO {
    private Long id;
    private Long showId;
    private Long seatId;
    private String seatNumber;
    private String seatType;
    private String status;
    private Double price;
}
