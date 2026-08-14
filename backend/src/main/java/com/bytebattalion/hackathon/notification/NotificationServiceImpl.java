package com.bytebattalion.hackathon.notification;

import com.bytebattalion.hackathon.dto.response.NotificationResponse;
import com.bytebattalion.hackathon.entity.User;
import com.bytebattalion.hackathon.exception.ForbiddenException;
import com.bytebattalion.hackathon.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;

    @Override
    @Transactional
    public NotificationResponse create(User user, String title, String message, String type) {
        Notification notification = notificationRepository.save(Notification.builder()
                .user(user).title(title).message(message).type(type).read(false).build());
        log.info("Notification created: type={}, userId={}, notificationId={}", type, user.getId(), notification.getId());
        return NotificationResponse.from(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications(User user, boolean unreadOnly, int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 100);
        List<Notification> notifications = unreadOnly
                ? notificationRepository.findByUserAndReadFalseOrderByCreatedAtDesc(user).stream().limit(safeLimit).toList()
                : notificationRepository.findByUserOrderByCreatedAtDesc(user, PageRequest.of(0, safeLimit));
        return notifications.stream().map(NotificationResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(User user) {
        return notificationRepository.countByUserAndReadFalse(user);
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId, User user) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));
        if (!notification.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("You cannot modify another user's notification");
        }
        notification.setRead(true);
        notificationRepository.save(notification);
        log.debug("Notification marked as read: notificationId={}, userId={}", notificationId, user.getId());
    }

    @Override
    @Transactional
    public void markAllAsRead(User user) {
        List<Notification> unread = notificationRepository.findByUserAndReadFalseOrderByCreatedAtDesc(user);
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
        log.info("Marked {} notifications as read for userId={}", unread.size(), user.getId());
    }
}
