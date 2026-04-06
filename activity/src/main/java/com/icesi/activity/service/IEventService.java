package com.icesi.activity.service;

import com.icesi.activity.model.Event;
import com.icesi.activity.model.EventRegistration;

import java.util.List;
import java.util.Optional;

public interface IEventService {

    // ── CRUD Evento ───────────────────────────────────────────────────────────
    Event create(Event event, Long createdByUserId);
    Event update(Long id, Event details);
    Optional<Event> findById(Long id);
    List<Event> findAll();
    void delete(Long id);

    // ── QUERIES ───────────────────────────────────────────────────────────────
    List<Event> findUpcoming();
    List<Event> findByType(String type);
    List<Event> findBySpace(Long spaceId);

    // ── REGISTRATION ──────────────────────────────────────────────────────────
    EventRegistration register(Long eventId, Long userId);
    void cancelRegistration(Long eventId, Long userId);
    List<EventRegistration> getRegistrations(Long eventId);
    List<Event> findRegisteredByUser(Long userId);
    boolean isRegistered(Long eventId, Long userId);
}