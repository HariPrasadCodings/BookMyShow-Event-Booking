package com.bookmyshow.bookingservice.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.bookmyshow.bookingservice.dto.BookingRequestDTO;
import com.bookmyshow.bookingservice.dto.BookingResponseDTO;

public interface BookingService {

    CompletableFuture<BookingResponseDTO> createBooking(BookingRequestDTO dto);

    BookingResponseDTO getBookingById(String id);

    List<BookingResponseDTO> getBookingsByUserId(String userId);

    BookingResponseDTO confirmBooking(String bookingId);

    BookingResponseDTO cancelBooking(String bookingId);

    List<BookingResponseDTO> getAllBookings();
}
