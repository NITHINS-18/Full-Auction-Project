package com.auction.service;

import com.auction.entity.Notification;
import com.auction.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.SimpleMailMessage;
import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    /**
     * Create a new notification for a user.
     */
    public Notification createNotification(Notification notification) {
        return notificationRepository.save(notification);
    }

    /**
     * Send a simple email notification to a user.
     * @param to recipient email address
     * @param subject email subject
     * @param body plain text body
     */
    public void sendEmail(String to, String subject, String body) {
        if (mailSender == null) {
            System.err.println("WARNING: No JavaMailSender configured. Cannot send email notification to " + to);
            System.out.println("=========================================");
            System.out.println("EMAIL NOTIFICATION FOR: " + to);
            System.out.println("SUBJECT: " + subject);
            System.out.println("BODY: " + body);
            System.out.println("=========================================");
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("WARNING: Failed to send email notification to " + to + " due to mail server issue: " + e.getMessage());
        }
    }

    /**
     * Get all unread notifications for a user.
     */
    public List<Notification> getUnreadNotifications(Long userId) {
        return notificationRepository.findByUserIdAndIsReadFalse(userId);
    }

    /**
     * Mark a notification as read.
     */
    public Notification markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + notificationId));
        notification.setRead(true);
        return notificationRepository.save(notification);
    }
}
