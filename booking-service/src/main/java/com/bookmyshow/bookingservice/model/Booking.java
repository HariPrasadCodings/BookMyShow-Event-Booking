package com.bookmyshow.bookingservice.model;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "bookings")
public class Booking {

    @Id
    private String id;
    private String eventId;
    private String userId;
    private List<String> seats;
    private int numberOfSeats;
    private double totalAmount;
    private BookingStatus status;
    private String eventTitle;
    private LocalDateTime bookingDate;
    private LocalDateTime updatedAt;
}
