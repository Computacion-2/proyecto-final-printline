package com.icesi.activity.controller;

import com.icesi.activity.model.Recommendation;
import com.icesi.activity.security.CustomUserDetails;
import com.icesi.activity.service.IRecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationApiController {

    private final IRecommendationService recommendationService;

    // GET /api/recommendations
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Recommendation>> getAll() {
        return ResponseEntity.ok(recommendationService.findAll());
    }

    // GET /api/recommendations/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Recommendation> getById(@PathVariable Long id) {
        return recommendationService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/recommendations/my  — current user receives
    @GetMapping("/my")
    public ResponseEntity<List<Recommendation>> getMine(Authentication auth) {
        Long uid = extractUserId(auth);
        return ResponseEntity.ok(recommendationService.findByUser(uid));
    }

    // GET /api/recommendations/my/unread
    @GetMapping("/my/unread")
    public ResponseEntity<List<Recommendation>> getUnread(Authentication auth) {
        return ResponseEntity.ok(
                recommendationService.findUnreadByUser(extractUserId(auth)));
    }

    // GET /api/recommendations/my/unread/count
    @GetMapping("/my/unread/count")
    public ResponseEntity<Map<String, Long>> countUnread(Authentication auth) {
        return ResponseEntity.ok(Map.of("unread",
                recommendationService.countUnreadByUser(extractUserId(auth))));
    }

    // GET /api/recommendations/user/{userId}  — TRAINER or ADMIN
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<Recommendation>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(recommendationService.findByUser(userId));
    }

    // GET /api/recommendations/trainer/{trainerId}
    @GetMapping("/trainer/{trainerId}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<Recommendation>> getByTrainer(@PathVariable Long trainerId) {
        return ResponseEntity.ok(recommendationService.findByTrainer(trainerId));
    }

    // POST /api/recommendations?trainerId=&userId=
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<Recommendation> create(
            @RequestBody Recommendation rec,
            @RequestParam Long trainerId,
            @RequestParam Long userId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recommendationService.create(rec, trainerId, userId));
    }

    // PUT /api/recommendations/{id}
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<Recommendation> update(
            @PathVariable Long id,
            @RequestBody Recommendation details) {
        return ResponseEntity.ok(recommendationService.update(id, details));
    }

    // POST /api/recommendations/{id}/read
    @PostMapping("/{id}/read")
    public ResponseEntity<Recommendation> markRead(@PathVariable Long id) {
        return ResponseEntity.ok(recommendationService.markAsRead(id));
    }

    // DELETE /api/recommendations/{id}
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        recommendationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Long extractUserId(Authentication auth) {
        if (auth.getPrincipal() instanceof CustomUserDetails ud) return ud.getId();
        throw new RuntimeException("Usuario no autenticado");
    }
}
