package com.smarthomerentalplatform.service.impl;

import com.smarthomerentalplatform.exception.BadRequestException;
import com.smarthomerentalplatform.exception.ErrorInfo;
import com.smarthomerentalplatform.exception.NotFoundException;
import com.smarthomerentalplatform.exception.code.DomainCode;
import com.smarthomerentalplatform.model.response.NotificationResponse;
import com.smarthomerentalplatform.model.response.PageResponse;
import com.smarthomerentalplatform.repository.NotificationRepository;
import com.smarthomerentalplatform.repository.UserRepository;
import com.smarthomerentalplatform.repository.entity.Notification;
import com.smarthomerentalplatform.repository.entity.User;
import com.smarthomerentalplatform.security.CurrentUserService;
import com.smarthomerentalplatform.service.NotificationService;
import com.smarthomerentalplatform.util.AppConstant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    @Override
    @Transactional
    public void create(User user, String title, String message) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title);
        notification.setMessage(message);
        notificationRepository.save(notification);
    }

    @Override
    public PageResponse<NotificationResponse> getCurrentUserNotifications(int page, int size) {
        if (page < 0 || size < 1 || size > AppConstant.MAX_PAGE_SIZE) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        Long userId = currentUserService.getCurrentUserId();
        if (!userRepository.existsById(userId)) {
            throw new NotFoundException(new ErrorInfo(DomainCode.USER_NOT_FOUND));
        }
        Page<Notification> notifications = notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size));
        List<NotificationResponse> content = new ArrayList<>();
        for (Notification notification : notifications.getContent()) {
            content.add(new NotificationResponse(notification.getId(), notification.getTitle(),
                    notification.getMessage(), notification.getReadAt(), notification.getCreatedAt()));
        }
        return new PageResponse<>(content, notifications.getNumber(), notifications.getSize(),
                notifications.getTotalElements(), notifications.getTotalPages(), notifications.isLast());
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(Long notificationId) {
        if (notificationId == null || notificationId < 1) {
            throw new BadRequestException(new ErrorInfo(DomainCode.INVALID_REQUEST));
        }
        Notification notification = notificationRepository.findByIdAndUserId(
                        notificationId, currentUserService.getCurrentUserId())
                .orElseThrow(() -> new NotFoundException(new ErrorInfo(DomainCode.NOTIFICATION_NOT_FOUND)));
        if (notification.getReadAt() == null) notification.setReadAt(java.time.Instant.now());
        return new NotificationResponse(notification.getId(), notification.getTitle(), notification.getMessage(),
                notification.getReadAt(), notification.getCreatedAt());
    }
}
