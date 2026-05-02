package com.bookmyshow.notificationservice.service;

import java.util.List;

import com.bookmyshow.notificationservice.dto.BookingEvent;
import com.bookmyshow.notificationservice.model.Notification;

public interface NotificationService {

    void processBookingEvent(BookingEvent bookingEvent);

    List<Notification> getNotificationsByUserId(String userId);

    List<Notification> getAllNotifications();
}
