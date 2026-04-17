package com.icesi.activity.repository;

import com.icesi.activity.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipientIdOrderBySendDateDesc(Long recipientId);

    List<Notification> findByRecipientIdAndReadFlagFalseOrderBySendDateDesc(Long recipientId);

    List<Notification> findBySenderId(Long senderId);

    List<Notification> findByNotificationType(String type);

    long countByRecipientIdAndReadFlagFalse(Long recipientId);
}