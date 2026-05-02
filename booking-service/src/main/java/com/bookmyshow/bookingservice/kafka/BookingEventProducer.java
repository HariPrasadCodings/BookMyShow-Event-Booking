package com.bookmyshow.bookingservice.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.bookmyshow.bookingservice.config.KafkaProducerConfig;
import com.bookmyshow.bookingservice.dto.BookingEvent;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class BookingEventProducer {

    private static final Logger log = LoggerFactory.getLogger(BookingEventProducer.class);
    private final @NonNull KafkaTemplate<String, BookingEvent> kafkaTemplate;

    public void publishBookingEvent(BookingEvent bookingEvent) {
        log.info("Publishing booking event: {} for bookingId: {}",
                bookingEvent.getStatus(), bookingEvent.getBookingId());
        kafkaTemplate.send(KafkaProducerConfig.BOOKING_TOPIC,
                bookingEvent.getBookingId(), bookingEvent);
    }
}
