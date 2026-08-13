package com.campussync.service.impl;

import com.campussync.dto.response.NotificationResponse;
import com.campussync.entity.Notification;
import com.campussync.entity.User;
import com.campussync.enums.NotificationType;
import com.campussync.exception.ResourceNotFoundException;
import com.campussync.repository.NotificationRepository;
import com.campussync.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Transactional
    public void createNotification(Long userId, String title, String message,
                                   NotificationType type, Long relatedEventId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        Notification n = Notification.builder()
            .user(user).title(title).message(message)
            .type(type).relatedEventId(relatedEventId).build();
        notificationRepository.save(n);
    }

    @Transactional
    public void broadcastToUsers(List<Long> userIds, String title, String message,
                                  NotificationType type, Long relatedEventId) {
        List<User> users = userRepository.findAllById(userIds);
        List<Notification> notifications = users.stream().map(u ->
            Notification.builder().user(u).title(title).message(message)
                .type(type).relatedEventId(relatedEventId).build()
        ).collect(Collectors.toList());
        notificationRepository.saveAll(notifications);
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getUserNotifications(Long userId, int page, int size) {
        return notificationRepository
            .findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size))
            .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Transactional
    public void markAllRead(Long userId) {
        notificationRepository.markAllReadByUserId(userId);
    }

    @Transactional
    public void markRead(Long notificationId, Long userId) {
        Notification n = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new ResourceNotFoundException("Notification", notificationId));
        if (!n.getUser().getId().equals(userId)) {
            throw new RuntimeException("Not authorized to read this notification");
        }
        n.setIsRead(true);
        notificationRepository.save(n);
    }

    private NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
            .id(n.getId()).title(n.getTitle()).message(n.getMessage())
            .type(n.getType()).isRead(n.getIsRead())
            .relatedEventId(n.getRelatedEventId()).createdAt(n.getCreatedAt())
            .build();
    }
}
