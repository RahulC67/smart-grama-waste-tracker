package com.grama.waste.service;

import com.grama.waste.entity.*;
import com.grama.waste.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public void createNotification(User user, String message, String type, GarbageReport report) {
        Notification n = Notification.builder()
            .user(user)
            .message(message)
            .type(type)
            .report(report)
            .read(false)
            .build();
        notificationRepository.save(n);
    }

    public void notifyComplaintSubmitted(GarbageReport report) {
        createNotification(report.getCitizen(),
            "Your complaint #" + report.getId() + " has been submitted successfully.",
            "SUBMITTED", report);
    }

    public void notifyCleanerAssigned(GarbageReport report) {
        createNotification(report.getCitizen(),
            "Complaint #" + report.getId() + " has been assigned to a cleaner.",
            "ASSIGNED", report);
        if (report.getCleaner() != null) {
            createNotification(report.getCleaner(),
                "You have been assigned complaint #" + report.getId() + " at " + report.getLocation(),
                "ASSIGNED", report);
        }
    }

    public void notifyWorkStarted(GarbageReport report) {
        createNotification(report.getCitizen(),
            "Cleaner has started working on complaint #" + report.getId() + ".",
            "IN_PROGRESS", report);
    }

    public void notifyCompleted(GarbageReport report) {
        createNotification(report.getCitizen(),
            "Your complaint #" + report.getId() + " has been resolved. Thank you!",
            "COMPLETED", report);
    }

    public List<Notification> getUserNotifications(User user) {
        return notificationRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<Notification> getUnreadNotifications(User user) {
        return notificationRepository.findByUserAndReadFalseOrderByCreatedAtDesc(user);
    }

    public long countUnread(User user) {
        return notificationRepository.countByUserAndReadFalse(user);
    }

    public void markAllRead(User user) {
        List<Notification> unread = notificationRepository.findByUserAndReadFalseOrderByCreatedAtDesc(user);
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
    }

    public void markRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(n -> {
            n.setRead(true);
            notificationRepository.save(n);
        });
    }
}
