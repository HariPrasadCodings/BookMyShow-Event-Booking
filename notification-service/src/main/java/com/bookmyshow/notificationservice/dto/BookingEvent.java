package com.bookmyshow.notificationservice.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingEvent {

    private String bookingId;
    private String eventId;
    private String userId;
    private String eventTitle;
    private int numberOfSeats;
    private double totalAmount;
    private String status;
    private LocalDateTime timestamp;
}
