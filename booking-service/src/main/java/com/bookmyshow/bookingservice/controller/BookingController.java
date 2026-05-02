package com.bookmyshow.bookingservice.controller;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bookmyshow.bookingservice.dto.BookingRequestDTO;
import com.bookmyshow.bookingservice.dto.BookingResponseDTO;
import com.bookmyshow.bookingservice.service.BookingService;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class BookingController {

    private final @NonNull BookingService bookingService;

    @PostMapping("/create")
    public CompletableFuture<ResponseEntity<BookingResponseDTO>> createBooking(
            @RequestBody BookingRequestDTO dto) {
        return bookingService.createBooking(dto)
                .thenApply(response -> new ResponseEntity<>(response, HttpStatus.CREATED));
    }

    @GetMapping("/getBookingById/{id}")
    public ResponseEntity<BookingResponseDTO> getBookingById(@PathVariable String id) {
        return new ResponseEntity<>(bookingService.getBookingById(id), HttpStatus.OK);
    }

    @GetMapping("/getBookingsByUserId/{userId}")
    public ResponseEntity<List<BookingResponseDTO>> getBookingsByUserId(@PathVariable String userId) {
        return new ResponseEntity<>(bookingService.getBookingsByUserId(userId), HttpStatus.OK);
    }

    @PutMapping("/confirmBooking/{id}")
    public ResponseEntity<BookingResponseDTO> confirmBooking(@PathVariable String id) {
        return new ResponseEntity<>(bookingService.confirmBooking(id), HttpStatus.OK);
    }

    @PutMapping("/cancelBooking/{id}")
    public ResponseEntity<BookingResponseDTO> cancelBooking(@PathVariable String id) {
        return new ResponseEntity<>(bookingService.cancelBooking(id), HttpStatus.OK);
    }

    @GetMapping("/getAllBookings")
    public ResponseEntity<List<BookingResponseDTO>> getAllBookings() {
        return new ResponseEntity<>(bookingService.getAllBookings(), HttpStatus.OK);
    }
}
