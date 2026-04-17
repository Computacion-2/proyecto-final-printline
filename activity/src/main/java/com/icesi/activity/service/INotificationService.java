package com.icesi.activity.service;

import com.icesi.activity.model.Notification;

import java.util.List;
import java.util.Optional;

public interface INotificationService {

    Notification send(Long recipientId, Long senderId, String type,
                      String title, String content, String priority);
    Notification sendSystem(Long recipientId, String title, String content);
    void broadcastToAll(String type, String title, String content, String priority);
    Optional<Notification> findById(Long id);
    List<Notification> findAll();
    void delete(Long id);

    List<Notification> findByRecipient(Long recipientId);
    List<Notification> findUnreadByRecipient(Long recipientId);
    long countUnread(Long recipientId);
    Notification markAsRead(Long id);
    void markAllAsRead(Long recipientId);
}