package com.playnow.service;

import com.playnow.exception.ResourceNotFoundException;
import com.playnow.model.Notification;
import com.playnow.model.User;
import com.playnow.repository.NotificationRepository;
import com.playnow.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Creates and reads user notifications.
 */
@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(NotificationRepository notificationRepository, UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Notification create(User user, String type, String message) {
        return notificationRepository.save(new Notification(user, type, message));
    }

    /** Notifications of a user, newest first. */
    @Transactional(readOnly = true)
    public List<Notification> listByUser(Integer userId) {
        requireUser(userId);
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    /** Marks every unread notification of a user as read and returns how many changed. */
    @Transactional
    public int markAllAsRead(Integer userId) {
        requireUser(userId);
        List<Notification> unread = notificationRepository.findByUserIdAndReadFalse(userId);
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
        return unread.size();
    }

    /** Marks one notification as read. Only its owner can do it. */
    @Transactional
    public Notification markAsRead(Integer notificationId, Integer userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .filter(n -> n.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("No existe la notificación con id " + notificationId + "."));
        notification.setRead(true);
        return notificationRepository.save(notification);
    }

    private void requireUser(Integer userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("No existe el usuario con id " + userId + ".");
        }
    }
}
