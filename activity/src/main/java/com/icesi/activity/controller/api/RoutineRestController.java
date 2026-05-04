package com.icesi.activity.controller.api;

import com.icesi.activity.dto.*;
import com.icesi.activity.mapper.RoutineMapper;
import com.icesi.activity.model.Routine;
import com.icesi.activity.model.RoutineDetail;
import com.icesi.activity.model.Exercise;
import com.icesi.activity.security.CustomUserDetails;
import com.icesi.activity.service.IExerciseService;
import com.icesi.activity.service.IRoutineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/routines")
@RequiredArgsConstructor
public class RoutineRestController {

    private final IRoutineService  routineService;
    private final IExerciseService exerciseService;
    private final RoutineMapper    routineMapper;

    @GetMapping
    public ResponseEntity<List<RoutineResponseDto>> getMine(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(routineMapper.toDtoList(routineService.findActiveByOwner(uid)));
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<RoutineResponseDto>> getAll() {
        return ResponseEntity.ok(routineMapper.toDtoList(routineService.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoutineResponseDto> getById(@PathVariable Long id) {
        Routine r = routineService.findById(id)
                .orElseThrow(() -> new RuntimeException("Rutina con id " + id + " no encontrada"));
        return ResponseEntity.ok(routineMapper.toDto(r));
    }

    @GetMapping("/templates")
    public ResponseEntity<List<RoutineResponseDto>> getTemplates() {
        return ResponseEntity.ok(routineMapper.toDtoList(routineService.findTemplates()));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<RoutineResponseDto>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(routineMapper.toDtoList(routineService.findByOwner(userId)));
    }

    @PostMapping
    public ResponseEntity<RoutineResponseDto> create(@Valid @RequestBody RoutineCreateDto dto,
                                                     Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        Routine entity = routineMapper.toEntity(dto);
        Routine saved  = routineService.create(entity, uid);
        return ResponseEntity.status(HttpStatus.CREATED).body(routineMapper.toDto(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RoutineResponseDto> update(@PathVariable Long id,
                                                     @RequestBody RoutineUpdateDto dto) {
        // Fetch existing routine to preserve non-nullable fields
        Routine existing = routineService.findById(id)
                .orElseThrow(() -> new RuntimeException("Rutina con id " + id + " no encontrada"));

        // Only update fields that came in the request
        if (dto.getRoutineName()     != null) existing.setRoutineName(dto.getRoutineName());
        if (dto.getRoutineDesc()     != null) existing.setRoutineDesc(dto.getRoutineDesc());
        if (dto.getWeeklyFrequency() != null) existing.setWeeklyFrequency(dto.getWeeklyFrequency());
        if (dto.getStartDate()       != null) existing.setStartDate(dto.getStartDate());
        if (dto.getEndDate()         != null) existing.setEndDate(dto.getEndDate());
        if (dto.getIsTemplate()      != null) existing.setIsTemplate(dto.getIsTemplate());

        return ResponseEntity.ok(routineMapper.toDto(routineService.update(id, existing)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        routineService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/details")
    public ResponseEntity<List<RoutineDetailDto>> getDetails(@PathVariable Long id) {
        return ResponseEntity.ok(
                routineService.getDetails(id).stream()
                        .map(routineMapper::detailToDto).toList());
    }

    @PostMapping("/{id}/exercises")
    public ResponseEntity<RoutineResponseDto> addExercise(@PathVariable Long id,
                                                          @Valid @RequestBody RoutineDetailCreateDto dto) {
        Exercise ex = exerciseService.findById(dto.getExerciseId())
                .orElseThrow(() -> new RuntimeException("Ejercicio no encontrado"));
        RoutineDetail detail = new RoutineDetail();
        detail.setExercise(ex);
        detail.setOrderNumber(dto.getOrderNumber());
        detail.setRepetitions(dto.getRepetitions());
        detail.setSetsNumber(dto.getSetsNumber());
        detail.setWeekDay(dto.getWeekDay());
        detail.setRestSeconds(dto.getRestSeconds());
        detail.setWeightValue(dto.getWeightValue());
        detail.setNotesText(dto.getNotesText());
        Routine updated = routineService.addExercise(id, detail);
        return ResponseEntity.ok(routineMapper.toDto(updated));
    }

    @DeleteMapping("/{routineId}/exercises/{detailId}")
    public ResponseEntity<Void> removeExercise(@PathVariable Long routineId,
                                               @PathVariable Long detailId) {
        routineService.removeExercise(detailId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{templateId}/adopt")
    public ResponseEntity<RoutineResponseDto> adopt(@PathVariable Long templateId,
                                                    Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(routineMapper.toDto(routineService.adoptTemplate(templateId, uid)));
    }
}