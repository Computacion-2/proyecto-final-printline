package com.icesi.activity.service;

import com.icesi.activity.model.Message;

import java.util.List;
import java.util.Optional;

public interface IMessageService {

    Message send(Long senderId, Long receiverId, String content);
    Message reply(Long parentMessageId, Long senderId, String content);
    Optional<Message> findById(Long id);
    List<Message> findAll();
    void delete(Long id);

    List<Message> findBySender(Long senderId);
    List<Message> findByReceiver(Long receiverId);
    List<Message> findConversation(Long userId1, Long userId2);
    List<Message> findReplies(Long parentMessageId);
    Message markAsRead(Long id);
    long countUnread(Long receiverId);
    List<Long> findContactIds(Long userId);
}