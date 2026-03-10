package com.bookmyshow.bookingservice.dto;

import lombok.Data;
import java.util.List;

@Data
public class LockSeatsRequest {
    private Long showId;
    private List<Long> showSeatIds;
    private String paymentMethod;
}
