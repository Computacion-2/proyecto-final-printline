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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Ejercicios", description = "Catálogo de ejercicios — lectura pública, escritura TRAINER/ADMIN")
@RestController
@RequestMapping("/api/exercises")
@RequiredArgsConstructor
public class ExerciseRestController {

    private final IExerciseService exerciseService;
    private final ExerciseMapper   exerciseMapper;

    @Operation(summary = "Listar ejercicios activos", description = "Filtrar por tipo con ?type=CARDIO|FUERZA|MOVILIDAD|FUNCIONAL. Acceso público.")
    @GetMapping
    public ResponseEntity<List<ExerciseResponseDto>> getAll(
            @RequestParam(required = false) String type) {
        var list = (type != null) ? exerciseService.findByType(type) : exerciseService.findActive();
        return ResponseEntity.ok(exerciseMapper.toDtoList(list));
    }

    @Operation(summary = "Obtener ejercicio por ID", description = "Acceso público.")
    @GetMapping("/{id}")
    public ResponseEntity<ExerciseResponseDto> getById(@PathVariable Long id) {
        Exercise ex = exerciseService.findById(id)
                .orElseThrow(() -> new RuntimeException("Ejercicio con id " + id + " no encontrado"));
        return ResponseEntity.ok(exerciseMapper.toDto(ex));
    }

    @Operation(summary = "Listar ejercicios predefinidos", description = "Acceso público.")
    @GetMapping("/predefined")
    public ResponseEntity<List<ExerciseResponseDto>> getPredefined() {
        return ResponseEntity.ok(exerciseMapper.toDtoList(exerciseService.findPredefined()));
    }

    @Operation(summary = "Listar todos los ejercicios (incluye inactivos)", description = "Solo ADMIN y TRAINER.")
    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<ExerciseResponseDto>> getAll2() {
        return ResponseEntity.ok(exerciseMapper.toDtoList(exerciseService.findAll()));
    }

    @Operation(summary = "Crear ejercicio")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<ExerciseResponseDto> create(@Valid @RequestBody ExerciseCreateDto dto,
                                                      Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        Exercise entity = exerciseMapper.toEntity(dto);
        Exercise saved  = exerciseService.create(entity, uid);
        return ResponseEntity.status(HttpStatus.CREATED).body(exerciseMapper.toDto(saved));
    }

    @Operation(summary = "Actualizar ejercicio")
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

    @Operation(summary = "Eliminar ejercicio (soft delete)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        exerciseService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
