package com.bookmyshow.eventservice.service;

import java.util.List;
import java.util.Optional;

import com.bookmyshow.eventservice.dto.EventRequestDTO;
import com.bookmyshow.eventservice.dto.EventResponseDTO;

public interface EventService {

    EventResponseDTO createEvent(EventRequestDTO eventRequestDTO);

    Optional<EventResponseDTO> getEventById(String id);

    List<EventResponseDTO> getAllEvents();

    List<EventResponseDTO> getEventsByCategory(String category);

    List<EventResponseDTO> searchEvents(String keyword);

    List<EventResponseDTO> getEventsSortedByDate();

    List<EventResponseDTO> getEventsSortedByPrice(String order);

    List<EventResponseDTO> getAvailableEvents();

    EventResponseDTO updateEvent(String id, EventRequestDTO eventRequestDTO);

    void deleteEvent(String id);

    void updateAvailableSeats(String eventId, int seatsBooked);
}
