package com.bookmyshow.bookingservice.service.impl;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.bookmyshow.bookingservice.dto.BookingEvent;
import com.bookmyshow.bookingservice.dto.BookingRequestDTO;
import com.bookmyshow.bookingservice.dto.BookingResponseDTO;
import com.bookmyshow.bookingservice.kafka.BookingEventProducer;
import com.bookmyshow.bookingservice.model.Booking;
import com.bookmyshow.bookingservice.model.BookingStatus;
import com.bookmyshow.bookingservice.repository.BookingRepository;
import com.bookmyshow.bookingservice.service.BookingService;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingServiceImpl.class);

    private final @NonNull BookingRepository bookingRepository;
    private final @NonNull BookingEventProducer bookingEventProducer;
    private final @NonNull WebClient webClient;

    @Value("${event.service.url}")
    private String eventServiceUrl;

    // JAVA 8: Function for entity-to-DTO conversion
    private final Function<Booking, BookingResponseDTO> bookingToResponseDTO = booking -> {
        BookingResponseDTO dto = new BookingResponseDTO();
        dto.setId(booking.getId());
        dto.setEventId(booking.getEventId());
        dto.setUserId(booking.getUserId());
        dto.setSeats(booking.getSeats());
        dto.setNumberOfSeats(booking.getNumberOfSeats());
        dto.setTotalAmount(booking.getTotalAmount());
        dto.setStatus(booking.getStatus());
        dto.setEventTitle(booking.getEventTitle());
        dto.setBookingDate(booking.getBookingDate());
        return dto;
    };

    // JAVA 8: CompletableFuture for async booking creation
    @Override
    public CompletableFuture<BookingResponseDTO> createBooking(BookingRequestDTO dto) {
        return CompletableFuture.supplyAsync(() -> {
            // Step 1: Fetch event details from Event Service using WebClient
            Map eventDetails = webClient.get()
                    .uri(eventServiceUrl + "/api/v1/events/getEventById/" + dto.getEventId())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            String eventTitle = (String) eventDetails.get("title");
            double price = ((Number) eventDetails.get("price")).doubleValue();
            int availableSeats = ((Number) eventDetails.get("availableSeats")).intValue();

            // Step 2: Validate seat availability
            if (dto.getSeats().size() > availableSeats) {
                throw new RuntimeException("Not enough seats available. Available: "
                        + availableSeats + ", Requested: " + dto.getSeats().size());
            }

            // JAVA 8: Stream to calculate total
            double totalAmount = dto.getSeats().stream()
                    .mapToDouble(seat -> price)
                    .sum();

            // Step 3: Create and save booking
            Booking booking = new Booking();
            booking.setEventId(dto.getEventId());
            booking.setUserId(dto.getUserId());
            booking.setSeats(dto.getSeats());
            booking.setNumberOfSeats(dto.getSeats().size());
            booking.setTotalAmount(totalAmount);
            booking.setStatus(BookingStatus.PENDING);
            booking.setEventTitle(eventTitle);
            booking.setBookingDate(LocalDateTime.now());
            booking.setUpdatedAt(LocalDateTime.now());

            Booking savedBooking = bookingRepository.save(booking);

            // Step 4: Publish BOOKING_CREATED event to Kafka
            BookingEvent bookingEvent = new BookingEvent(
                    savedBooking.getId(),
                    savedBooking.getEventId(),
                    savedBooking.getUserId(),
                    eventTitle,
                    savedBooking.getNumberOfSeats(),
                    savedBooking.getTotalAmount(),
                    "BOOKING_CREATED",
                    LocalDateTime.now()
            );
            bookingEventProducer.publishBookingEvent(bookingEvent);

            log.info("Booking created with id: {}", savedBooking.getId());
            return bookingToResponseDTO.apply(savedBooking);
        });
    }

    // JAVA 8: Optional.orElseThrow
    @Override
    public BookingResponseDTO getBookingById(String id) {
        return bookingRepository.findById(id)
                .map(bookingToResponseDTO)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + id));
    }

    // JAVA 8: Stream + sorted + collect
    @Override
    public List<BookingResponseDTO> getBookingsByUserId(String userId) {
        return bookingRepository.findByUserId(userId)
                .stream()
                .sorted(Comparator.comparing(Booking::getBookingDate).reversed())
                .map(bookingToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public BookingResponseDTO confirmBooking(String bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + bookingId));

        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setUpdatedAt(LocalDateTime.now());
        Booking savedBooking = bookingRepository.save(booking);

        // JAVA 8: CompletableFuture.runAsync for fire-and-forget seat update
        CompletableFuture.runAsync(() -> {
            webClient.put()
                    .uri(eventServiceUrl + "/api/v1/events/updateSeats/"
                            + booking.getEventId() + "?seatsBooked=" + booking.getNumberOfSeats())
                    .retrieve()
                    .bodyToMono(Void.class)
                    .subscribe();
        });

        // Publish BOOKING_CONFIRMED event
        BookingEvent bookingEvent = new BookingEvent(
                savedBooking.getId(),
                savedBooking.getEventId(),
                savedBooking.getUserId(),
                savedBooking.getEventTitle(),
                savedBooking.getNumberOfSeats(),
                savedBooking.getTotalAmount(),
                "BOOKING_CONFIRMED",
                LocalDateTime.now()
        );
        bookingEventProducer.publishBookingEvent(bookingEvent);

        return bookingToResponseDTO.apply(savedBooking);
    }

    @Override
    public BookingResponseDTO cancelBooking(String bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + bookingId));

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setUpdatedAt(LocalDateTime.now());
        Booking savedBooking = bookingRepository.save(booking);

        // Publish BOOKING_CANCELLED event
        BookingEvent bookingEvent = new BookingEvent(
                savedBooking.getId(),
                savedBooking.getEventId(),
                savedBooking.getUserId(),
                savedBooking.getEventTitle(),
                savedBooking.getNumberOfSeats(),
                savedBooking.getTotalAmount(),
                "BOOKING_CANCELLED",
                LocalDateTime.now()
        );
        bookingEventProducer.publishBookingEvent(bookingEvent);

        return bookingToResponseDTO.apply(savedBooking);
    }

    @Override
    public List<BookingResponseDTO> getAllBookings() {
        return bookingRepository.findAll()
                .stream()
                .map(bookingToResponseDTO)
                .collect(Collectors.toList());
    }
}
