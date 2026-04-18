package com.icesi.activity.controller;

import com.icesi.activity.model.Progress;
import com.icesi.activity.security.CustomUserDetails;
import com.icesi.activity.service.IProgressService;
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
public class ProgressApiController {

    private final IProgressService progressService;

    // GET /api/progress
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Progress>> getAll() {
        return ResponseEntity.ok(progressService.findAll());
    }

    // GET /api/progress/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Progress> getById(@PathVariable Long id) {
        return progressService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/progress/my
    @GetMapping("/my")
    public ResponseEntity<List<Progress>> getMine(Authentication auth) {
        return ResponseEntity.ok(progressService.findByUser(extractUserId(auth)));
    }

    // GET /api/progress/my/stats
    @GetMapping("/my/stats")
    public ResponseEntity<Map<String, Object>> getMyStats(Authentication auth) {
        return ResponseEntity.ok(progressService.getStatsByUser(extractUserId(auth)));
    }

    // GET /api/progress/my/weekly
    @GetMapping("/my/weekly")
    public ResponseEntity<Map<String, Object>> getWeekly(Authentication auth) {
        return ResponseEntity.ok(progressService.getWeeklyStats(extractUserId(auth)));
    }

    // GET /api/progress/my/range?from=&to=
    @GetMapping("/my/range")
    public ResponseEntity<List<Progress>> getMyRange(
            Authentication auth,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(
                progressService.findByUserAndPeriod(extractUserId(auth), from, to));
    }

    // GET /api/progress/user/{userId}  — TRAINER or ADMIN
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<Progress>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(progressService.findByUser(userId));
    }

    // GET /api/progress/user/{userId}/stats
    @GetMapping("/user/{userId}/stats")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<Map<String, Object>> getStatsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(progressService.getStatsByUser(userId));
    }

    // GET /api/progress/user/{userId}/weekly
    @GetMapping("/user/{userId}/weekly")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<Map<String, Object>> getWeeklyByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(progressService.getWeeklyStats(userId));
    }

    // GET /api/progress/session/{sessionId}
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<List<Progress>> getBySession(@PathVariable Long sessionId) {
        return ResponseEntity.ok(progressService.findBySession(sessionId));
    }

    // POST /api/progress?userId=&exerciseId=&sessionId=
    @PostMapping
    public ResponseEntity<Progress> record(
            @RequestBody Progress progress,
            @RequestParam Long userId,
            @RequestParam Long exerciseId,
            @RequestParam Long sessionId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(progressService.record(progress, userId, exerciseId, sessionId));
    }

    // PUT /api/progress/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Progress> update(
            @PathVariable Long id,
            @RequestBody Progress details) {
        return ResponseEntity.ok(progressService.update(id, details));
    }

    // DELETE /api/progress/{id}
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        progressService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Long extractUserId(Authentication auth) {
        if (auth.getPrincipal() instanceof CustomUserDetails ud) return ud.getId();
        throw new RuntimeException("Usuario no autenticado");
    }
}
