package com.bookmyshow.eventservice.service.impl;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.bookmyshow.eventservice.dto.EventRequestDTO;
import com.bookmyshow.eventservice.dto.EventResponseDTO;
import com.bookmyshow.eventservice.model.Event;
import com.bookmyshow.eventservice.repository.EventRepository;
import com.bookmyshow.eventservice.service.EventService;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final @NonNull EventRepository eventRepository;

    // JAVA 8: Functional Interface for DTO conversion
    private final Function<Event, EventResponseDTO> eventToResponseDTO = event -> {
        EventResponseDTO dto = new EventResponseDTO();
        dto.setId(event.getId());
        dto.setTitle(event.getTitle());
        dto.setDescription(event.getDescription());
        dto.setVenue(event.getVenue());
        dto.setEventDate(event.getEventDate());
        dto.setCategory(event.getCategory());
        dto.setPrice(event.getPrice());
        dto.setAvailableSeats(event.getAvailableSeats());
        dto.setTotalSeats(event.getTotalSeats());
        dto.setImageUrl(event.getImageUrl());
        return dto;
    };

    @Override
    public EventResponseDTO createEvent(EventRequestDTO dto) {
        Event event = new Event();
        event.setTitle(dto.getTitle());
        event.setDescription(dto.getDescription());
        event.setVenue(dto.getVenue());
        event.setEventDate(dto.getEventDate());
        event.setCategory(dto.getCategory());
        event.setPrice(dto.getPrice());
        event.setAvailableSeats(dto.getTotalSeats());
        event.setTotalSeats(dto.getTotalSeats());
        event.setImageUrl(dto.getImageUrl());
        event.setCreatedAt(LocalDateTime.now());
        event.setUpdatedAt(LocalDateTime.now());

        Event savedEvent = eventRepository.save(event);
        // JAVA 8: Function.apply() - using functional interface
        return eventToResponseDTO.apply(savedEvent);
    }

    // JAVA 8: Optional for null-safe retrieval
    @Override
    public Optional<EventResponseDTO> getEventById(String id) {
        return eventRepository.findById(id)
                .map(eventToResponseDTO);
    }

    // JAVA 8: Stream API + Method Reference
    @Override
    public List<EventResponseDTO> getAllEvents() {
        return eventRepository.findAll()
                .stream()
                .map(eventToResponseDTO)
                .collect(Collectors.toList());
    }

    // JAVA 8: Stream filter with Lambda
    @Override
    public List<EventResponseDTO> getEventsByCategory(String category) {
        return eventRepository.findAll()
                .stream()
                .filter(event -> event.getCategory().equalsIgnoreCase(category))
                .map(eventToResponseDTO)
                .collect(Collectors.toList());
    }

    // JAVA 8: Predicate (Functional Interface) + Stream
    @Override
    public List<EventResponseDTO> searchEvents(String keyword) {
        Predicate<Event> titleMatch = event ->
                event.getTitle().toLowerCase().contains(keyword.toLowerCase());
        Predicate<Event> venueMatch = event ->
                event.getVenue().toLowerCase().contains(keyword.toLowerCase());
        Predicate<Event> categoryMatch = event ->
                event.getCategory().toLowerCase().contains(keyword.toLowerCase());

        // JAVA 8: Predicate.or() chaining
        return eventRepository.findAll()
                .stream()
                .filter(titleMatch.or(venueMatch).or(categoryMatch))
                .map(eventToResponseDTO)
                .collect(Collectors.toList());
    }

    // JAVA 8: Stream sorted with Comparator.comparing + Method Reference
    @Override
    public List<EventResponseDTO> getEventsSortedByDate() {
        return eventRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Event::getEventDate))
                .map(eventToResponseDTO)
                .collect(Collectors.toList());
    }

    // JAVA 8: Conditional sorting with ternary + Stream
    @Override
    public List<EventResponseDTO> getEventsSortedByPrice(String order) {
        Comparator<Event> priceComparator = Comparator.comparingDouble(Event::getPrice);
        return eventRepository.findAll()
                .stream()
                .sorted("desc".equalsIgnoreCase(order)
                        ? priceComparator.reversed()
                        : priceComparator)
                .map(eventToResponseDTO)
                .collect(Collectors.toList());
    }

    // JAVA 8: Stream filter for available seats
    @Override
    public List<EventResponseDTO> getAvailableEvents() {
        return eventRepository.findAll()
                .stream()
                .filter(event -> event.getAvailableSeats() > 0)
                .filter(event -> event.getEventDate().isAfter(LocalDateTime.now()))
                .sorted(Comparator.comparing(Event::getEventDate))
                .map(eventToResponseDTO)
                .collect(Collectors.toList());
    }

    // JAVA 8: Optional.orElseThrow with Lambda
    @Override
    public EventResponseDTO updateEvent(String id, EventRequestDTO dto) {
        Event existingEvent = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));

        existingEvent.setTitle(dto.getTitle());
        existingEvent.setDescription(dto.getDescription());
        existingEvent.setVenue(dto.getVenue());
        existingEvent.setEventDate(dto.getEventDate());
        existingEvent.setCategory(dto.getCategory());
        existingEvent.setPrice(dto.getPrice());
        existingEvent.setTotalSeats(dto.getTotalSeats());
        existingEvent.setImageUrl(dto.getImageUrl());
        existingEvent.setUpdatedAt(LocalDateTime.now());

        return eventToResponseDTO.apply(eventRepository.save(existingEvent));
    }

    @Override
    public void deleteEvent(String id) {
        eventRepository.deleteById(id);
    }

    @Override
    public void updateAvailableSeats(String eventId, int seatsBooked) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + eventId));
        event.setAvailableSeats(event.getAvailableSeats() - seatsBooked);
        event.setUpdatedAt(LocalDateTime.now());
        eventRepository.save(event);
    }
}
