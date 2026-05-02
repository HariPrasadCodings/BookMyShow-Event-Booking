package com.bookmyshow.bookingservice.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.bookmyshow.bookingservice.model.BookingStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingResponseDTO {

    private String id;
    private String eventId;
    private String userId;
    private List<String> seats;
    private int numberOfSeats;
    private double totalAmount;
    private BookingStatus status;
    private String eventTitle;
    private LocalDateTime bookingDate;
}
