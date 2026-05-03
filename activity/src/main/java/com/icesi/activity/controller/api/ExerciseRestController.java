package com.icesi.activity.controller.api;

import com.icesi.activity.dto.*;
import com.icesi.activity.mapper.ExerciseMapper;
import com.icesi.activity.model.Exercise;
import com.icesi.activity.security.CustomUserDetails;
import com.icesi.activity.service.IExerciseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/exercises")
@RequiredArgsConstructor
public class ExerciseRestController {

    private final IExerciseService exerciseService;
    private final ExerciseMapper   exerciseMapper;

    @GetMapping
    public ResponseEntity<List<ExerciseResponseDto>> getAll(
            @RequestParam(required = false) String type) {
        var list = (type != null) ? exerciseService.findByType(type) : exerciseService.findActive();
        return ResponseEntity.ok(exerciseMapper.toDtoList(list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExerciseResponseDto> getById(@PathVariable Long id) {
        Exercise ex = exerciseService.findById(id)
                .orElseThrow(() -> new RuntimeException("Ejercicio con id " + id + " no encontrado"));
        return ResponseEntity.ok(exerciseMapper.toDto(ex));
    }

    @GetMapping("/predefined")
    public ResponseEntity<List<ExerciseResponseDto>> getPredefined() {
        return ResponseEntity.ok(exerciseMapper.toDtoList(exerciseService.findPredefined()));
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<ExerciseResponseDto>> getAll2() {
        return ResponseEntity.ok(exerciseMapper.toDtoList(exerciseService.findAll()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<ExerciseResponseDto> create(@Valid @RequestBody ExerciseCreateDto dto,
                                                      Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        Exercise entity = exerciseMapper.toEntity(dto);
        Exercise saved  = exerciseService.create(entity, uid);
        return ResponseEntity.status(HttpStatus.CREATED).body(exerciseMapper.toDto(saved));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<ExerciseResponseDto> update(@PathVariable Long id,
                                                      @RequestBody ExerciseUpdateDto dto) {
        Exercise patch = new Exercise();
        patch.setExerciseName(dto.getExerciseName());
        patch.setExerciseType(dto.getExerciseType());
        patch.setExerciseDesc(dto.getExerciseDesc());
        patch.setEstimatedDuration(dto.getEstimatedDuration());
        patch.setDifficultyLevel(dto.getDifficultyLevel());
        patch.setVideoUrl(dto.getVideoUrl());
        patch.setImageUrl(dto.getImageUrl());
        patch.setIsPredefined(dto.getIsPredefined());
        return ResponseEntity.ok(exerciseMapper.toDto(exerciseService.update(id, patch)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        exerciseService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
