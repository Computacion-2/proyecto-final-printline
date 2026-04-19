package com.icesi.activity.service.impl;

import com.icesi.activity.model.Message;
import com.icesi.activity.model.User;
import com.icesi.activity.repository.MessageRepository;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.service.IMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements IMessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public Message send(Long senderId, Long receiverId, String content) {
        if (content == null || content.isBlank()) {
            throw new RuntimeException("El contenido del mensaje no puede estar vacío");
        }
        if (senderId.equals(receiverId)) {
            throw new RuntimeException("No puedes enviarte un mensaje a ti mismo");
        }

        User sender   = userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("Remitente no encontrado"));
        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new RuntimeException("Destinatario no encontrado"));

        Message msg = new Message();
        msg.setSender(sender);
        msg.setReceiver(receiver);
        msg.setMessageContent(content.trim());
        msg.setSendDate(LocalDateTime.now());
        msg.setReadFlag(false);

        return messageRepository.save(msg);
    }

    @Override
    @Transactional
    public Message reply(Long parentMessageId, Long senderId, String content) {
        Message parent = messageRepository.findById(parentMessageId)
                .orElseThrow(() -> new RuntimeException("Mensaje original no encontrado"));

        if (!parent.getSender().getId().equals(senderId) &&
                !parent.getReceiver().getId().equals(senderId)) {
            throw new RuntimeException("No puedes responder a un mensaje en el que no participas");
        }

        Long receiverId = parent.getSender().getId().equals(senderId)
                ? parent.getReceiver().getId()
                : parent.getSender().getId();

        Message reply = send(senderId, receiverId, content);
        reply.setParentMessage(parent);
        return messageRepository.save(reply);
    }

    @Override
    public Optional<Message> findById(Long id) {
        return messageRepository.findById(id);
    }

    @Override
    public List<Message> findAll() {
        return messageRepository.findAll();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!messageRepository.existsById(id)) {
            throw new RuntimeException("Mensaje no encontrado");
        }
        messageRepository.deleteById(id);
    }

    @Override
    public List<Message> findBySender(Long senderId) {
        return messageRepository.findBySenderIdOrderBySendDateDesc(senderId);
    }

    @Override
    public List<Message> findByReceiver(Long receiverId) {
        return messageRepository.findByReceiverIdOrderBySendDateDesc(receiverId);
    }

    @Override
    public List<Message> findConversation(Long userId1, Long userId2) {
        return messageRepository.findConversation(userId1, userId2);
    }

    @Override
    public List<Message> findReplies(Long parentMessageId) {
        return messageRepository.findByParentMessageId(parentMessageId);
    }

    @Override
    @Transactional
    public Message markAsRead(Long id) {
        Message msg = messageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mensaje no encontrado"));
        msg.setReadFlag(true);
        msg.setReadDate(LocalDateTime.now());
        return messageRepository.save(msg);
    }

    @Override
    public long countUnread(Long receiverId) {
        return messageRepository.countByReceiverIdAndReadFlagFalse(receiverId);
    }

    @Override
    public List<Long> findContactIds(Long userId) {
        return messageRepository.findContactIds(userId);
    }
}