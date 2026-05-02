package com.bookmyshow.eventservice.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.bookmyshow.eventservice.model.Event;

public interface EventRepository extends MongoRepository<Event, String> {

    List<Event> findByCategory(String category);

    List<Event> findByVenueContainingIgnoreCase(String venue);

    List<Event> findByTitleContainingIgnoreCase(String title);
}
