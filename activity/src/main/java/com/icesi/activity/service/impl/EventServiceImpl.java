package com.icesi.activity.service.impl;

import com.icesi.activity.model.*;
import com.icesi.activity.repository.*;
import com.icesi.activity.service.IEventService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements IEventService {

    private final EventRepository            eventRepository;
    private final EventRegistrationRepository registrationRepository;
    private final UserRepository             userRepository;

    // ── CREATE ────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public Event create(Event event, Long createdByUserId) {
        User creator = userRepository.findById(createdByUserId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        event.setCreatedBy(creator);
        event.setCreationDate(LocalDateTime.now());
        if (event.getEventStatus() == null || event.getEventStatus().isBlank()) {
            event.setEventStatus("ACTIVO");
        }
        if (event.getCurrentEnrolled() == null) event.setCurrentEnrolled(0);
        if (event.getRequiresRegistration() == null) event.setRequiresRegistration(true);

        return eventRepository.save(event);
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public Event update(Long id, Event details) {
        Event e = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Evento no encontrado"));

        e.setEventName(details.getEventName());
        e.setEventDesc(details.getEventDesc());
        e.setEventType(details.getEventType());
        e.setEventDate(details.getEventDate());
        e.setDurationMinutes(details.getDurationMinutes());
        e.setMaxCapacity(details.getMaxCapacity());
        e.setEventStatus(details.getEventStatus());
        e.setRequiresRegistration(details.getRequiresRegistration());
        e.setImageUrl(details.getImageUrl());
        e.setPriceAmount(details.getPriceAmount());
        if (details.getSpace() != null) e.setSpace(details.getSpace());

        return eventRepository.save(e);
    }

    // ── READ ──────────────────────────────────────────────────────────────────
    @Override
    public Optional<Event> findById(Long id) {
        return eventRepository.findById(id);
    }

    @Override
    public List<Event> findAll() {
        return eventRepository.findAll();
    }

    @Override
    public List<Event> findUpcoming() {
        return eventRepository.findByEventDateAfter(LocalDateTime.now());
    }

    @Override
    public List<Event> findByType(String type) {
        return eventRepository.findByEventType(type);
    }

    @Override
    public List<Event> findBySpace(Long spaceId) {
        return eventRepository.findBySpaceId(spaceId);
    }

    // ── DELETE ────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public void delete(Long id) {
        Event e = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Evento no encontrado"));
        e.setEventStatus("CANCELADO");
        eventRepository.save(e);
    }

    // ── REGISTRATION ──────────────────────────────────────────────────────────
    @Override
    @Transactional
    public EventRegistration register(Long eventId, Long userId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Evento no encontrado"));
        User  user  = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Verificar cupo
        if (event.getMaxCapacity() != null
                && event.getCurrentEnrolled() >= event.getMaxCapacity()) {
            throw new RuntimeException("El evento no tiene cupos disponibles");
        }
        // Verificar registro previo activo
        boolean alreadyRegistered = registrationRepository.findAll().stream()
                .anyMatch(r -> r.getEvent().getId().equals(eventId)
                        && r.getUser().getId().equals(userId)
                        && !r.getCancelledFlag());
        if (alreadyRegistered) {
            throw new RuntimeException("Ya estás registrado en este evento");
        }

        EventRegistration reg = new EventRegistration();
        reg.setEvent(event);
        reg.setUser(user);
        reg.setRegistrationDate(LocalDateTime.now());
        reg.setNotificationSent(false);
        reg.setCancelledFlag(false);

        event.setCurrentEnrolled(event.getCurrentEnrolled() + 1);
        eventRepository.save(event);

        return registrationRepository.save(reg);
    }

    @Override
    @Transactional
    public void cancelRegistration(Long eventId, Long userId) {
        EventRegistration reg = registrationRepository.findAll().stream()
                .filter(r -> r.getEvent().getId().equals(eventId)
                        && r.getUser().getId().equals(userId)
                        && !r.getCancelledFlag())
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No tienes registro activo para este evento"));

        reg.setCancelledFlag(true);
        reg.setCancellationDate(LocalDateTime.now());
        registrationRepository.save(reg);

        Event event = reg.getEvent();
        if (event.getCurrentEnrolled() > 0) {
            event.setCurrentEnrolled(event.getCurrentEnrolled() - 1);
            eventRepository.save(event);
        }
    }

    @Override
    public List<EventRegistration> getRegistrations(Long eventId) {
        return registrationRepository.findAll().stream()
                .filter(r -> r.getEvent().getId().equals(eventId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Event> findRegisteredByUser(Long userId) {
        return registrationRepository.findAll().stream()
                .filter(r -> r.getUser().getId().equals(userId) && !r.getCancelledFlag())
                .map(EventRegistration::getEvent)
                .collect(Collectors.toList());
    }

    @Override
    public boolean isRegistered(Long eventId, Long userId) {
        return registrationRepository.findAll().stream()
                .anyMatch(r -> r.getEvent().getId().equals(eventId)
                        && r.getUser().getId().equals(userId)
                        && !r.getCancelledFlag());
    }
}