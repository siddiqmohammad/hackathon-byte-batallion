package com.bytebattalion.hackathon.controller;

import com.bytebattalion.hackathon.dto.response.NotificationResponse;
import com.bytebattalion.hackathon.notification.NotificationService;
import com.bytebattalion.hackathon.security.SecurityUser;
import com.bytebattalion.hackathon.util.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "User notification inbox and read/unread management")
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping
    public ApiResponse<List<NotificationResponse>> getNotifications(
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @RequestParam(defaultValue = "50") int limit,
            @AuthenticationPrincipal SecurityUser currentUser) {
        return ApiResponse.success("Notifications fetched successfully",
                notificationService.getMyNotifications(currentUser.getUser(), unreadOnly, limit));
    }

    @GetMapping("/unread-count")
    public ApiResponse<Long> getUnreadCount(@AuthenticationPrincipal SecurityUser currentUser) {
        return ApiResponse.success("Unread notification count fetched successfully",
                notificationService.getUnreadCount(currentUser.getUser()));
    }

    @PutMapping("/{id}/read")
    public ApiResponse<Void> markAsRead(@PathVariable Long id,
                                         @AuthenticationPrincipal SecurityUser currentUser) {
        notificationService.markAsRead(id, currentUser.getUser());
        return ApiResponse.success("Notification marked as read");
    }

    @PutMapping("/read-all")
    public ApiResponse<Void> markAllAsRead(@AuthenticationPrincipal SecurityUser currentUser) {
        notificationService.markAllAsRead(currentUser.getUser());
        return ApiResponse.success("All notifications marked as read");
    }
}
