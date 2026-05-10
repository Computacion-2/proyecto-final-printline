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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Eventos", description = "Gestión de eventos y clases — registro de usuarios a eventos")
@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventRestController {

    private final IEventService eventService;
    private final EventMapper   eventMapper;

    @Operation(summary = "Listar eventos próximos", description = "Filtrar por ?type=CLASE|TORNEO|TALLER. Acceso público.")
    @GetMapping
    public ResponseEntity<List<EventResponseDto>> getUpcoming(
            @RequestParam(required = false) String type) {
        var list = (type != null) ? eventService.findByType(type) : eventService.findUpcoming();
        return ResponseEntity.ok(eventMapper.toDtoList(list));
    }

    @Operation(summary = "Listar todos los eventos", description = "Solo ADMIN y TRAINER.")
    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<EventResponseDto>> getAll() {
        return ResponseEntity.ok(eventMapper.toDtoList(eventService.findAll()));
    }

    @Operation(summary = "Obtener evento por ID")
    @GetMapping("/{id}")
    public ResponseEntity<EventResponseDto> getById(@PathVariable Long id) {
        Event ev = eventService.findById(id)
                .orElseThrow(() -> new RuntimeException("Evento con id " + id + " no encontrado"));
        return ResponseEntity.ok(eventMapper.toDto(ev));
    }

    @Operation(summary = "Mis eventos registrados")
    @GetMapping("/my")
    public ResponseEntity<List<EventResponseDto>> getMine(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(eventMapper.toDtoList(eventService.findRegisteredByUser(uid)));
    }

    @Operation(summary = "Crear evento")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<EventResponseDto> create(@Valid @RequestBody EventCreateDto dto,
                                                   Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        Event entity = eventMapper.toEntity(dto);
        Event saved  = eventService.create(entity, uid);
        return ResponseEntity.status(HttpStatus.CREATED).body(eventMapper.toDto(saved));
    }

    @Operation(summary = "Actualizar evento")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<EventResponseDto> update(@PathVariable Long id,
                                                   @RequestBody EventUpdateDto dto) {
        // Fetch existing to preserve non-nullable fields
        Event existing = eventService.findById(id)
                .orElseThrow(() -> new RuntimeException("Evento con id " + id + " no encontrado"));

        if (dto.getEventName()          != null) existing.setEventName(dto.getEventName());
        if (dto.getEventDesc()          != null) existing.setEventDesc(dto.getEventDesc());
        if (dto.getEventType()          != null) existing.setEventType(dto.getEventType());
        if (dto.getEventDate()          != null) existing.setEventDate(dto.getEventDate());
        if (dto.getDurationMinutes()    != null) existing.setDurationMinutes(dto.getDurationMinutes());
        if (dto.getMaxCapacity()        != null) existing.setMaxCapacity(dto.getMaxCapacity());
        if (dto.getEventStatus()        != null) existing.setEventStatus(dto.getEventStatus());
        if (dto.getRequiresRegistration() != null) existing.setRequiresRegistration(dto.getRequiresRegistration());
        if (dto.getImageUrl()           != null) existing.setImageUrl(dto.getImageUrl());
        if (dto.getPriceAmount()        != null) existing.setPriceAmount(dto.getPriceAmount());

        return ResponseEntity.ok(eventMapper.toDto(eventService.update(id, existing)));
    }

    @Operation(summary = "Cancelar/eliminar evento")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        eventService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Inscribirse a un evento")
    @PostMapping("/{id}/register")
    public ResponseEntity<Map<String, Object>> register(@PathVariable Long id, Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        var reg = eventService.register(id, uid);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Inscripción exitosa", "registrationId", reg.getId()));
    }

    @Operation(summary = "Cancelar inscripción a evento")
    @DeleteMapping("/{id}/register")
    public ResponseEntity<Void> cancelRegistration(@PathVariable Long id, Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        eventService.cancelRegistration(id, uid);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Ver inscritos a un evento")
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