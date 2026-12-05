package com.stommarket24.service;

import com.stommarket24.domain.AppUser;
import com.stommarket24.domain.Notification;
import com.stommarket24.repo.NotificationRepository;
import com.stommarket24.web.ApiException;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** In-account notifications. A user only ever sees and changes their own. */
@Service
public class NotificationService {
    private final NotificationRepository notifications;

    public NotificationService(NotificationRepository notifications) { this.notifications = notifications; }

    @Transactional(readOnly = true)
    public List<Notification> list(AppUser u) { return notifications.findByUserIdOrderByIdDesc(u.getId(), PageRequest.of(0, 50)); }

    @Transactional(readOnly = true)
    public long unread(AppUser u) { return notifications.countByUserIdAndReadAtIsNull(u.getId()); }

    @Transactional
    public void markRead(AppUser u, Long id) {
        notifications.findByIdAndUserId(id, u.getId()).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found")).markRead();
    }

    @Transactional
    public int markAllRead(AppUser u) { return notifications.markAllRead(u.getId(), LocalDateTime.now()); }
}
