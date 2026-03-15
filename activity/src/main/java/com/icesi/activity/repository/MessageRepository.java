package com.icesi.activity.repository;

import com.icesi.activity.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findBySenderIdOrderBySendDateDesc(Long senderId);

    List<Message> findByReceiverIdOrderBySendDateDesc(Long receiverId);

    List<Message> findBySenderIdAndReceiverIdOrderBySendDateDesc(Long senderId, Long receiverId);

    List<Message> findByParentMessageId(Long parentMessageId);
}