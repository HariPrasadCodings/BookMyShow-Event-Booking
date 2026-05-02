package com.bookmyshow.notificationservice.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.bookmyshow.notificationservice.dto.BookingEvent;
import com.bookmyshow.notificationservice.service.NotificationService;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class BookingEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(BookingEventConsumer.class);
    private final @NonNull NotificationService notificationService;

    @KafkaListener(topics = "booking-events", groupId = "notification-group")
    public void consumeBookingEvent(BookingEvent bookingEvent) {
        log.info("Received booking event: {} for bookingId: {}",
                bookingEvent.getStatus(), bookingEvent.getBookingId());
        notificationService.processBookingEvent(bookingEvent);
    }
}
