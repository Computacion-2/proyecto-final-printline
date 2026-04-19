package com.icesi.activity.controller;

import com.icesi.activity.model.WorkoutSession;
import com.icesi.activity.security.CustomUserDetails;
import com.icesi.activity.service.IWorkoutSessionService;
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
public class WorkoutSessionApiController {

    private final IWorkoutSessionService sessionService;

    // GET /api/sessions
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<WorkoutSession>> getAll() {
        return ResponseEntity.ok(sessionService.findAll());
    }

    // GET /api/sessions/{id}
    @GetMapping("/{id}")
    public ResponseEntity<WorkoutSession> getById(@PathVariable Long id) {
        return sessionService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/sessions/my current user's sessions
    @GetMapping("/my")
    public ResponseEntity<List<WorkoutSession>> getMySessions(Authentication auth) {
        Long uid = extractUserId(auth);
        return ResponseEntity.ok(sessionService.findByUser(uid));
    }

    // GET /api/sessions/my/recent?limit=5
    @GetMapping("/my/recent")
    public ResponseEntity<List<WorkoutSession>> getRecentSessions(
            Authentication auth,
            @RequestParam(defaultValue = "5") int limit) {
        Long uid = extractUserId(auth);
        return ResponseEntity.ok(sessionService.findRecent(uid, limit));
    }

    // GET /api/sessions/my/stats
    @GetMapping("/my/stats")
    public ResponseEntity<Map<String, Object>> getMyStats(Authentication auth) {
        Long uid = extractUserId(auth);
        return ResponseEntity.ok(Map.of("totalSessions", sessionService.countByUser(uid)));
    }

    // GET /api/sessions/user/{userId}  — ADMIN or TRAINER
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<WorkoutSession>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(sessionService.findByUser(userId));
    }

    // GET /api/sessions/user/{userId}/range?from=&to=
    @GetMapping("/user/{userId}/range")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<WorkoutSession>> getByUserAndRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(sessionService.findByUserAndPeriod(userId, from, to));
    }

    // POST /api/sessions/start?routineId=
    @PostMapping("/start")
    public ResponseEntity<WorkoutSession> start(
            Authentication auth,
            @RequestParam(required = false) Long routineId) {
        Long uid = extractUserId(auth);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sessionService.startSession(uid, routineId));
    }

    // POST /api/sessions/{id}/end
    @PostMapping("/{id}/end")
    public ResponseEntity<WorkoutSession> end(@PathVariable Long id) {
        return ResponseEntity.ok(sessionService.endSession(id));
    }

    // PUT /api/sessions/{id}
    @PutMapping("/{id}")
    public ResponseEntity<WorkoutSession> update(
            @PathVariable Long id,
            @RequestBody WorkoutSession details) {
        return ResponseEntity.ok(sessionService.update(id, details));
    }

    // DELETE /api/sessions/{id}
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        sessionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Long extractUserId(Authentication auth) {
        if (auth.getPrincipal() instanceof CustomUserDetails ud) return ud.getId();
        throw new RuntimeException("Usuario no autenticado");
    }
}

