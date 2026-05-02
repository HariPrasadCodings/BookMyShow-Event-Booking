package com.bookmyshow.notificationservice.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.bookmyshow.notificationservice.model.Notification;

public interface NotificationRepository extends MongoRepository<Notification, String> {

    List<Notification> findByUserId(String userId);

    List<Notification> findByBookingId(String bookingId);
}
