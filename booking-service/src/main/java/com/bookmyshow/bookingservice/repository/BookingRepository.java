package com.bookmyshow.bookingservice.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.bookmyshow.bookingservice.model.Booking;

public interface BookingRepository extends MongoRepository<Booking, String> {

    List<Booking> findByUserId(String userId);

    List<Booking> findByEventId(String eventId);
}
