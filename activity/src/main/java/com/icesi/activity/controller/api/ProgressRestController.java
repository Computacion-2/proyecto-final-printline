package com.icesi.activity.controller.api;

import com.icesi.activity.dto.*;
import com.icesi.activity.mapper.ProgressMapper;
import com.icesi.activity.model.Progress;
import com.icesi.activity.security.CustomUserDetails;
import com.icesi.activity.service.IProgressService;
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
@RequestMapping("/api/progress")
@RequiredArgsConstructor
public class ProgressRestController {

    private final IProgressService progressService;
    private final ProgressMapper   mapper;

    /** GET /api/progress — ADMIN only */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ProgressResponseDto>> getAll() {
        return ResponseEntity.ok(mapper.toDtoList(progressService.findAll()));
    }

    /** GET /api/progress/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<ProgressResponseDto> getById(@PathVariable Long id) {
        Progress p = progressService.findById(id)
                .orElseThrow(() -> new RuntimeException("Progreso con id " + id + " no encontrado"));
        return ResponseEntity.ok(mapper.toDto(p));
    }

    /** GET /api/progress/my */
    @GetMapping("/my")
    public ResponseEntity<List<ProgressResponseDto>> getMine(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(mapper.toDtoList(progressService.findByUser(uid)));
    }

    /** GET /api/progress/my/stats */
    @GetMapping("/my/stats")
    public ResponseEntity<Map<String, Object>> getMyStats(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(progressService.getStatsByUser(uid));
    }

    /** GET /api/progress/my/weekly */
    @GetMapping("/my/weekly")
    public ResponseEntity<Map<String, Object>> getWeekly(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(progressService.getWeeklyStats(uid));
    }

    /** GET /api/progress/my/range?from=&to= */
    @GetMapping("/my/range")
    public ResponseEntity<List<ProgressResponseDto>> getMyRange(
            Authentication auth,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(mapper.toDtoList(progressService.findByUserAndPeriod(uid, from, to)));
    }

    /** GET /api/progress/user/{userId} — TRAINER or ADMIN */
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<ProgressResponseDto>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(mapper.toDtoList(progressService.findByUser(userId)));
    }

    /** GET /api/progress/user/{userId}/stats */
    @GetMapping("/user/{userId}/stats")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<Map<String, Object>> getStatsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(progressService.getStatsByUser(userId));
    }

    /** GET /api/progress/user/{userId}/weekly */
    @GetMapping("/user/{userId}/weekly")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<Map<String, Object>> getWeeklyByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(progressService.getWeeklyStats(userId));
    }

    /** GET /api/progress/session/{sessionId} */
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<List<ProgressResponseDto>> getBySession(@PathVariable Long sessionId) {
        return ResponseEntity.ok(mapper.toDtoList(progressService.findBySession(sessionId)));
    }

    /** POST /api/progress */
    @PostMapping
    public ResponseEntity<ProgressResponseDto> record(
            @Valid @RequestBody ProgressCreateDto dto,
            Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        Progress entity = new Progress();
        entity.setCompletedSets(dto.getCompletedSets());
        entity.setCompletedReps(dto.getCompletedReps());
        entity.setCompletedTime(dto.getCompletedTime());
        entity.setWeightUsed(dto.getWeightUsed());
        entity.setEffortLevel(dto.getEffortLevel());
        entity.setNotesText(dto.getNotesText());
        entity.setIsCompleted(dto.getIsCompleted());
        entity.setHeartRate(dto.getHeartRate());
        entity.setDistanceValue(dto.getDistanceValue());
        Progress saved = progressService.record(entity, uid, dto.getExerciseId(), dto.getWorkoutSessionId());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(saved));
    }

    /** PUT /api/progress/{id} */
    @PutMapping("/{id}")
    public ResponseEntity<ProgressResponseDto> update(
            @PathVariable Long id,
            @RequestBody ProgressCreateDto dto) {
        Progress patch = new Progress();
        patch.setCompletedSets(dto.getCompletedSets());
        patch.setCompletedReps(dto.getCompletedReps());
        patch.setCompletedTime(dto.getCompletedTime());
        patch.setWeightUsed(dto.getWeightUsed());
        patch.setEffortLevel(dto.getEffortLevel());
        patch.setNotesText(dto.getNotesText());
        patch.setIsCompleted(dto.getIsCompleted());
        patch.setHeartRate(dto.getHeartRate());
        patch.setDistanceValue(dto.getDistanceValue());
        return ResponseEntity.ok(mapper.toDto(progressService.update(id, patch)));
    }

    /** DELETE /api/progress/{id} */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        progressService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
