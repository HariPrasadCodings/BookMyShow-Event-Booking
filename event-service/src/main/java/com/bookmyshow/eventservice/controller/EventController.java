package com.bookmyshow.eventservice.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bookmyshow.eventservice.dto.EventRequestDTO;
import com.bookmyshow.eventservice.dto.EventResponseDTO;
import com.bookmyshow.eventservice.service.EventService;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class EventController {

    private final @NonNull EventService eventService;

    @PostMapping("/create")
    public ResponseEntity<EventResponseDTO> createEvent(@RequestBody EventRequestDTO dto) {
        return new ResponseEntity<>(eventService.createEvent(dto), HttpStatus.CREATED);
    }

    @GetMapping("/getEventById/{id}")
    public ResponseEntity<EventResponseDTO> getEventById(@PathVariable String id) {
        return eventService.getEventById(id)
                .map(dto -> new ResponseEntity<>(dto, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/getAllEvents")
    public ResponseEntity<List<EventResponseDTO>> getAllEvents() {
        return new ResponseEntity<>(eventService.getAllEvents(), HttpStatus.OK);
    }

    @GetMapping("/getEventsByCategory/{category}")
    public ResponseEntity<List<EventResponseDTO>> getEventsByCategory(@PathVariable String category) {
        return new ResponseEntity<>(eventService.getEventsByCategory(category), HttpStatus.OK);
    }

    @GetMapping("/searchEvents")
    public ResponseEntity<List<EventResponseDTO>> searchEvents(@RequestParam String keyword) {
        return new ResponseEntity<>(eventService.searchEvents(keyword), HttpStatus.OK);
    }

    @GetMapping("/getEventsSortedByDate")
    public ResponseEntity<List<EventResponseDTO>> getEventsSortedByDate() {
        return new ResponseEntity<>(eventService.getEventsSortedByDate(), HttpStatus.OK);
    }

    @GetMapping("/getEventsSortedByPrice")
    public ResponseEntity<List<EventResponseDTO>> getEventsSortedByPrice(
            @RequestParam(defaultValue = "asc") String order) {
        return new ResponseEntity<>(eventService.getEventsSortedByPrice(order), HttpStatus.OK);
    }

    @GetMapping("/getAvailableEvents")
    public ResponseEntity<List<EventResponseDTO>> getAvailableEvents() {
        return new ResponseEntity<>(eventService.getAvailableEvents(), HttpStatus.OK);
    }

    @PutMapping("/updateEvent/{id}")
    public ResponseEntity<EventResponseDTO> updateEvent(
            @PathVariable String id, @RequestBody EventRequestDTO dto) {
        return new ResponseEntity<>(eventService.updateEvent(id, dto), HttpStatus.OK);
    }

    @PutMapping("/updateSeats/{id}")
    public ResponseEntity<String> updateAvailableSeats(
            @PathVariable String id, @RequestParam int seatsBooked) {
        eventService.updateAvailableSeats(id, seatsBooked);
        return ResponseEntity.ok("Seats updated successfully!");
    }

    @DeleteMapping("/deleteEvent/{id}")
    public ResponseEntity<String> deleteEvent(@PathVariable String id) {
        eventService.deleteEvent(id);
        return ResponseEntity.ok("Event deleted successfully!");
    }
}
