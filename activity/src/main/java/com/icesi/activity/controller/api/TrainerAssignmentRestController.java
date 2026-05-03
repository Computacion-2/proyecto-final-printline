package com.icesi.activity.controller.api;

import com.icesi.activity.dto.*;
import com.icesi.activity.mapper.TrainerAssignmentMapper;
import com.icesi.activity.service.ITrainerAssignmentService;
import jakarta.validation.Valid;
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
public class TrainerAssignmentRestController {

    private final ITrainerAssignmentService assignmentService;
    private final TrainerAssignmentMapper   mapper;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TrainerAssignmentResponseDto>> getAll() {
        return ResponseEntity.ok(mapper.toDtoList(assignmentService.findAll()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<TrainerAssignmentResponseDto> getById(@PathVariable Long id) {
        var ta = assignmentService.findById(id)
                .orElseThrow(() -> new RuntimeException("Asignación con id " + id + " no encontrada"));
        return ResponseEntity.ok(mapper.toDto(ta));
    }

    @GetMapping("/trainer/{trainerId}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<TrainerAssignmentResponseDto>> getByTrainer(@PathVariable Long trainerId) {
        return ResponseEntity.ok(mapper.toDtoList(assignmentService.findActiveByTrainer(trainerId)));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<TrainerAssignmentResponseDto> getByUser(@PathVariable Long userId) {
        var ta = assignmentService.findActiveByUser(userId)
                .orElseThrow(() -> new RuntimeException("El usuario " + userId + " no tiene entrenador asignado"));
        return ResponseEntity.ok(mapper.toDto(ta));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TrainerAssignmentResponseDto> create(@Valid @RequestBody TrainerAssignmentCreateDto dto) {
        var saved = assignmentService.assign(dto.getTrainerId(), dto.getUserId(), dto.getNotesText());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(saved));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TrainerAssignmentResponseDto> update(@PathVariable Long id,
                                                               @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(mapper.toDto(assignmentService.update(id, body.get("notes"))));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        assignmentService.unassign(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/check")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<Map<String, Boolean>> check(@RequestParam Long trainerId,
                                                      @RequestParam Long userId) {
        return ResponseEntity.ok(Map.of("assigned", assignmentService.isAssigned(trainerId, userId)));
    }
}
