package com.icesi.activity.controller.api;

import com.icesi.activity.dto.*;
import com.icesi.activity.mapper.WorkoutSessionMapper;
import com.icesi.activity.model.WorkoutSession;
import com.icesi.activity.security.CustomUserDetails;
import com.icesi.activity.service.IWorkoutSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class WorkoutSessionRestController {

    private final IWorkoutSessionService sessionService;
    private final WorkoutSessionMapper   mapper;

    /** GET /api/sessions — ADMIN only: all sessions */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<WorkoutSessionResponseDto>> getAll() {
        return ResponseEntity.ok(mapper.toDtoList(sessionService.findAll()));
    }

    /** GET /api/sessions/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<WorkoutSessionResponseDto> getById(@PathVariable Long id) {
        WorkoutSession s = sessionService.findById(id)
                .orElseThrow(() -> new RuntimeException("Sesión con id " + id + " no encontrada"));
        return ResponseEntity.ok(mapper.toDto(s));
    }

    /** GET /api/sessions/my */
    @GetMapping("/my")
    public ResponseEntity<List<WorkoutSessionResponseDto>> getMine(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(mapper.toDtoList(sessionService.findByUser(uid)));
    }

    /** GET /api/sessions/my/recent?limit=5 */
    @GetMapping("/my/recent")
    public ResponseEntity<List<WorkoutSessionResponseDto>> getRecent(
            Authentication auth,
            @RequestParam(defaultValue = "5") int limit) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(mapper.toDtoList(sessionService.findRecent(uid, limit)));
    }

    /** GET /api/sessions/my/stats */
    @GetMapping("/my/stats")
    public ResponseEntity<Map<String, Object>> getMyStats(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(Map.of("totalSessions", sessionService.countByUser(uid)));
    }

    /** GET /api/sessions/user/{userId} — ADMIN / TRAINER */
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<WorkoutSessionResponseDto>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(mapper.toDtoList(sessionService.findByUser(userId)));
    }

    /** GET /api/sessions/user/{userId}/range?from=&to= */
    @GetMapping("/user/{userId}/range")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<WorkoutSessionResponseDto>> getByUserRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(mapper.toDtoList(sessionService.findByUserAndPeriod(userId, from, to)));
    }

    /** POST /api/sessions/start */
    @PostMapping("/start")
    public ResponseEntity<WorkoutSessionResponseDto> start(
            @RequestBody(required = false) WorkoutSessionCreateDto dto,
            Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        Long routineId = (dto != null) ? dto.getRoutineId() : null;
        WorkoutSession session = sessionService.startSession(uid, routineId);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(session));
    }

    /** POST /api/sessions/{id}/end */
    @PostMapping("/{id}/end")
    public ResponseEntity<WorkoutSessionResponseDto> end(@PathVariable Long id) {
        return ResponseEntity.ok(mapper.toDto(sessionService.endSession(id)));
    }

    /** PUT /api/sessions/{id} */
    @PutMapping("/{id}")
    public ResponseEntity<WorkoutSessionResponseDto> update(
            @PathVariable Long id,
            @RequestBody WorkoutSessionCreateDto dto) {
        WorkoutSession patch = new WorkoutSession();
        patch.setNotesText(dto.getNotesText());
        return ResponseEntity.ok(mapper.toDto(sessionService.update(id, patch)));
    }

    /** DELETE /api/sessions/{id} */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        sessionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}