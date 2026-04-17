package com.icesi.activity.service.impl;

import com.icesi.activity.model.Notification;
import com.icesi.activity.model.User;
import com.icesi.activity.repository.NotificationRepository;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.service.INotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements INotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public Notification send(Long recipientId, Long senderId, String type,
                             String title, String content, String priority) {
        User recipient = userRepository.findById(recipientId)
                .orElseThrow(() -> new RuntimeException("Destinatario no encontrado"));

        Notification notif = new Notification();
        notif.setRecipient(recipient);
        notif.setNotificationType(type != null ? type : "GENERAL");
        notif.setNotificationTitle(title);
        notif.setNotificationContent(content);
        notif.setSendDate(LocalDateTime.now());
        notif.setReadFlag(false);
        notif.setPriorityLevel(priority != null ? priority : "MEDIUM");

        if (senderId != null) {
            User sender = userRepository.findById(senderId)
                    .orElseThrow(() -> new RuntimeException("Remitente no encontrado"));
            notif.setSender(sender);
        }

        return notificationRepository.save(notif);
    }

    @Override
    @Transactional
    public Notification sendSystem(Long recipientId, String title, String content) {
        return send(recipientId, null, "SYSTEM", title, content, "MEDIUM");
    }

    @Override
    @Transactional
    public void broadcastToAll(String type, String title, String content, String priority) {
        List<User> allActive = userRepository.findAll().stream()
                .filter(User::getActive)
                .toList();

        for (User user : allActive) {
            Notification notif = new Notification();
            notif.setRecipient(user);
            notif.setNotificationType(type);
            notif.setNotificationTitle(title);
            notif.setNotificationContent(content);
            notif.setSendDate(LocalDateTime.now());
            notif.setReadFlag(false);
            notif.setPriorityLevel(priority != null ? priority : "MEDIUM");
            notificationRepository.save(notif);
        }
    }

    @Override
    public Optional<Notification> findById(Long id) {
        return notificationRepository.findById(id);
    }

    @Override
    public List<Notification> findAll() {
        return notificationRepository.findAll();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!notificationRepository.existsById(id)) {
            throw new RuntimeException("Notificación no encontrada");
        }
        notificationRepository.deleteById(id);
    }

    @Override
    public List<Notification> findByRecipient(Long recipientId) {
        return notificationRepository.findByRecipientIdOrderBySendDateDesc(recipientId);
    }

    @Override
    public List<Notification> findUnreadByRecipient(Long recipientId) {
        return notificationRepository.findByRecipientIdAndReadFlagFalseOrderBySendDateDesc(recipientId);
    }

    @Override
    public long countUnread(Long recipientId) {
        return notificationRepository.countByRecipientIdAndReadFlagFalse(recipientId);
    }

    @Override
    @Transactional
    public Notification markAsRead(Long id) {
        Notification notif = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notificación no encontrada"));
        notif.setReadFlag(true);
        notif.setReadDate(LocalDateTime.now());
        return notificationRepository.save(notif);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long recipientId) {
        List<Notification> unread = notificationRepository
                .findByRecipientIdAndReadFlagFalseOrderBySendDateDesc(recipientId);
        LocalDateTime now = LocalDateTime.now();
        unread.forEach(n -> { n.setReadFlag(true); n.setReadDate(now); });
        notificationRepository.saveAll(unread);
    }
}
