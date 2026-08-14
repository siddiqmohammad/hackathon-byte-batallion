package com.bytebattalion.hackathon.notification;

import com.bytebattalion.hackathon.dto.response.NotificationResponse;
import com.bytebattalion.hackathon.entity.User;

import java.util.List;

public interface NotificationService {
    NotificationResponse create(User user, String title, String message, String type);
    List<NotificationResponse> getMyNotifications(User user, boolean unreadOnly, int limit);
    long getUnreadCount(User user);
    void markAsRead(Long notificationId, User user);
    void markAllAsRead(User user);
}
