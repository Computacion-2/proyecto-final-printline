package com.icesi.activity.repository;

import com.icesi.activity.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByEventDateAfter(LocalDateTime date);

    List<Event> findBySpaceId(Long spaceId);

    List<Event> findByEventType(String eventType);

    List<Event> findByCreatedById(Long createdById);
}