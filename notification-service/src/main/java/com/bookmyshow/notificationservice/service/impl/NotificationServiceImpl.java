package com.bookmyshow.notificationservice.service.impl;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.bookmyshow.notificationservice.dto.BookingEvent;
import com.bookmyshow.notificationservice.model.Notification;
import com.bookmyshow.notificationservice.model.NotificationType;
import com.bookmyshow.notificationservice.repository.NotificationRepository;
import com.bookmyshow.notificationservice.service.NotificationService;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationServiceImpl.class);
    private final @NonNull NotificationRepository notificationRepository;

    // JAVA 8: Map of Functions for message generation (Strategy via Functional Interface)
    private final Map<String, Function<BookingEvent, String>> messageGenerators = Map.of(
            "BOOKING_CREATED", event -> String.format(
                    "Booking CREATED for '%s' - %d seats - Total: Rs.%.2f. Awaiting confirmation.",
                    event.getEventTitle(), event.getNumberOfSeats(), event.getTotalAmount()),
            "BOOKING_CONFIRMED", event -> String.format(
                    "Booking CONFIRMED for '%s' - %d seats - Total: Rs.%.2f. Enjoy the show!",
                    event.getEventTitle(), event.getNumberOfSeats(), event.getTotalAmount()),
            "BOOKING_CANCELLED", event -> String.format(
                    "Booking CANCELLED for '%s' - %d seats - Refund of Rs.%.2f will be processed.",
                    event.getEventTitle(), event.getNumberOfSeats(), event.getTotalAmount())
    );

    @Override
    public void processBookingEvent(BookingEvent bookingEvent) {
        // JAVA 8: Map.getOrDefault with Function
        String message = messageGenerators
                .getOrDefault(bookingEvent.getStatus(),
                        event -> "Unknown booking event for: " + event.getEventTitle())
                .apply(bookingEvent);

        Notification notification = new Notification();
        notification.setBookingId(bookingEvent.getBookingId());
        notification.setUserId(bookingEvent.getUserId());
        notification.setMessage(message);
        notification.setType(NotificationType.valueOf(bookingEvent.getStatus()));
        notification.setSentAt(LocalDateTime.now());

        notificationRepository.save(notification);

        log.info("========== NOTIFICATION SENT ==========");
        log.info("To User: {}", bookingEvent.getUserId());
        log.info("Type: {}", bookingEvent.getStatus());
        log.info("Message: {}", message);
        log.info("========================================");
    }

    // JAVA 8: Stream sorted by sentAt descending
    @Override
    public List<Notification> getNotificationsByUserId(String userId) {
        return notificationRepository.findByUserId(userId)
                .stream()
                .sorted(Comparator.comparing(Notification::getSentAt).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Notification::getSentAt).reversed())
                .collect(Collectors.toList());
    }
}
