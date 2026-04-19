package com.icesi.activity.controller;

import com.icesi.activity.model.TrainerAssignment;
import com.icesi.activity.service.ITrainerAssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
public class TrainerAssignmentApiController {

    private final ITrainerAssignmentService assignmentService;

    // GET /api/assignments
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TrainerAssignment>> getAll() {
        return ResponseEntity.ok(assignmentService.findAll());
    }

    // GET /api/assignments/{id}
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<TrainerAssignment> getById(@PathVariable Long id) {
        return assignmentService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/assignments/trainer/{trainerId}
    @GetMapping("/trainer/{trainerId}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<TrainerAssignment>> getByTrainer(@PathVariable Long trainerId) {
        return ResponseEntity.ok(assignmentService.findActiveByTrainer(trainerId));
    }

    // GET /api/assignments/user/{userId}
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<?> getByUser(@PathVariable Long userId) {
        return assignmentService.findActiveByUser(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/assignments
    // Body: { "trainerId": 1, "userId": 2, "notes": "..." }
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TrainerAssignment> assign(@RequestBody Map<String, Object> body) {
        Long trainerId = Long.valueOf(body.get("trainerId").toString());
        Long userId    = Long.valueOf(body.get("userId").toString());
        String notes   = body.containsKey("notes") ? body.get("notes").toString() : null;

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assignmentService.assign(trainerId, userId, notes));
    }

    // PUT /api/assignments/{id}
    // Body: { "notes": "..." }
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TrainerAssignment> update(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(assignmentService.update(id, body.get("notes")));
    }

    // DELETE /api/assignments/{id}  — unassign (soft delete)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> unassign(@PathVariable Long id) {
        assignmentService.unassign(id);
        return ResponseEntity.noContent().build();
    }

    // GET /api/assignments/check?trainerId=&userId=
    @GetMapping("/check")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<Map<String, Boolean>> check(
            @RequestParam Long trainerId,
            @RequestParam Long userId) {
        return ResponseEntity.ok(Map.of("assigned",
                assignmentService.isAssigned(trainerId, userId)));
    }
}