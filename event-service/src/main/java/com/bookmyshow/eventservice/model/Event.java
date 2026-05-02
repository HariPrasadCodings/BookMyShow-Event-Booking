package com.bookmyshow.eventservice.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "events")
public class Event {

    @Id
    private String id;
    private String title;
    private String description;
    private String venue;
    private LocalDateTime eventDate;
    private String category;       // MOVIE, CONCERT, COMEDY, SPORTS, THEATRE
    private double price;
    private int availableSeats;
    private int totalSeats;
    private String imageUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
