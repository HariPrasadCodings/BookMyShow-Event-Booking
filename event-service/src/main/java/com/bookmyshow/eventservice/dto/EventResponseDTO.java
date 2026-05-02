package com.bookmyshow.eventservice.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EventResponseDTO {

    private String id;
    private String title;
    private String description;
    private String venue;
    private LocalDateTime eventDate;
    private String category;
    private double price;
    private int availableSeats;
    private int totalSeats;
    private String imageUrl;
}
