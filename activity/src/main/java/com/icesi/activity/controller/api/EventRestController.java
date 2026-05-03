package com.icesi.activity.controller.api;

import com.icesi.activity.dto.*;
import com.icesi.activity.mapper.EventMapper;
import com.icesi.activity.model.Event;
import com.icesi.activity.security.CustomUserDetails;
import com.icesi.activity.service.IEventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventRestController {

    private final IEventService eventService;
    private final EventMapper   eventMapper;

    @GetMapping
    public ResponseEntity<List<EventResponseDto>> getUpcoming(
            @RequestParam(required = false) String type) {
        var list = (type != null) ? eventService.findByType(type) : eventService.findUpcoming();
        return ResponseEntity.ok(eventMapper.toDtoList(list));
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<EventResponseDto>> getAll() {
        return ResponseEntity.ok(eventMapper.toDtoList(eventService.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventResponseDto> getById(@PathVariable Long id) {
        Event ev = eventService.findById(id)
                .orElseThrow(() -> new RuntimeException("Evento con id " + id + " no encontrado"));
        return ResponseEntity.ok(eventMapper.toDto(ev));
    }

    @GetMapping("/my")
    public ResponseEntity<List<EventResponseDto>> getMine(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(eventMapper.toDtoList(eventService.findRegisteredByUser(uid)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<EventResponseDto> create(@Valid @RequestBody EventCreateDto dto,
                                                   Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        Event entity = eventMapper.toEntity(dto);
        Event saved  = eventService.create(entity, uid);
        return ResponseEntity.status(HttpStatus.CREATED).body(eventMapper.toDto(saved));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<EventResponseDto> update(@PathVariable Long id,
                                                   @RequestBody EventUpdateDto dto) {
        Event patch = new Event();
        patch.setEventName(dto.getEventName()); patch.setEventDesc(dto.getEventDesc());
        patch.setEventType(dto.getEventType()); patch.setEventDate(dto.getEventDate());
        patch.setDurationMinutes(dto.getDurationMinutes());
        patch.setMaxCapacity(dto.getMaxCapacity()); patch.setEventStatus(dto.getEventStatus());
        patch.setRequiresRegistration(dto.getRequiresRegistration());
        patch.setImageUrl(dto.getImageUrl()); patch.setPriceAmount(dto.getPriceAmount());
        return ResponseEntity.ok(eventMapper.toDto(eventService.update(id, patch)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        eventService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/register")
    public ResponseEntity<Map<String, Object>> register(@PathVariable Long id, Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        var reg = eventService.register(id, uid);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Inscripción exitosa", "registrationId", reg.getId()));
    }

    @DeleteMapping("/{id}/register")
    public ResponseEntity<Void> cancelRegistration(@PathVariable Long id, Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        eventService.cancelRegistration(id, uid);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/registrations")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<Map<String, Object>> getRegistrations(@PathVariable Long id) {
        var regs = eventService.getRegistrations(id);
        return ResponseEntity.ok(Map.of("eventId", id, "count", regs.size(), "registrations",
                regs.stream().map(r -> Map.of(
                        "userId", r.getUser().getId(),
                        "userName", r.getUser().getName(),
                        "date", r.getRegistrationDate().toString(),
                        "cancelled", r.getCancelledFlag()
                )).toList()));
    }
}