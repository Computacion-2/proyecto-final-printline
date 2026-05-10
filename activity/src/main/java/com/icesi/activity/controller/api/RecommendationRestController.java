package com.icesi.activity.controller.api;

import com.icesi.activity.dto.*;
import com.icesi.activity.mapper.RecommendationMapper;
import com.icesi.activity.model.Recommendation;
import com.icesi.activity.security.CustomUserDetails;
import com.icesi.activity.service.IRecommendationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Recomendaciones", description = "Recomendaciones de entrenadores hacia usuarios asignados")
@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationRestController {

    private final IRecommendationService recommendationService;
    private final RecommendationMapper   mapper;

    @Operation(summary = "Mis recomendaciones recibidas")
    @GetMapping("/my")
    public ResponseEntity<List<RecommendationResponseDto>> getMine(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(mapper.toDtoList(recommendationService.findByUser(uid)));
    }

    @Operation(summary = "Obtener recomendación por ID")
    @GetMapping("/{id}")
    public ResponseEntity<RecommendationResponseDto> getById(@PathVariable Long id) {
        Recommendation r = recommendationService.findById(id)
                .orElseThrow(() -> new RuntimeException("Recomendación con id " + id + " no encontrada"));
        return ResponseEntity.ok(mapper.toDto(r));
    }

    @Operation(summary = "Listar todas las recomendaciones", description = "Solo ADMIN.")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RecommendationResponseDto>> getAll() {
        return ResponseEntity.ok(mapper.toDtoList(recommendationService.findAll()));
    }

    @Operation(summary = "Recomendaciones para un usuario específico")
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<RecommendationResponseDto>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(mapper.toDtoList(recommendationService.findByUser(userId)));
    }

    @Operation(summary = "Mis recomendaciones no leídas")
    @GetMapping("/my/unread")
    public ResponseEntity<List<RecommendationResponseDto>> getUnread(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(mapper.toDtoList(recommendationService.findUnreadByUser(uid)));
    }

    @Operation(summary = "Cantidad de recomendaciones no leídas")
    @GetMapping("/my/unread/count")
    public ResponseEntity<Map<String, Long>> countUnread(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(Map.of("unread", recommendationService.countUnreadByUser(uid)));
    }

    @Operation(summary = "Crear recomendación para un usuario")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<RecommendationResponseDto> create(@Valid @RequestBody RecommendationCreateDto dto,
                                                            Authentication auth) {
        Long trainerId = ((CustomUserDetails) auth.getPrincipal()).getId();
        Recommendation entity = new Recommendation();
        entity.setRecommendationTitle(dto.getRecommendationTitle());
        entity.setRecommendationContent(dto.getRecommendationContent());
        entity.setRecommendationType(dto.getRecommendationType());
        entity.setValidUntilDate(dto.getValidUntilDate());
        Recommendation saved = recommendationService.create(entity, trainerId, dto.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(saved));
    }

    @Operation(summary = "Actualizar recomendación")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<RecommendationResponseDto> update(@PathVariable Long id,
                                                            @RequestBody RecommendationCreateDto dto) {
        Recommendation patch = new Recommendation();
        patch.setRecommendationTitle(dto.getRecommendationTitle());
        patch.setRecommendationContent(dto.getRecommendationContent());
        patch.setRecommendationType(dto.getRecommendationType());
        return ResponseEntity.ok(mapper.toDto(recommendationService.update(id, patch)));
    }

    @Operation(summary = "Marcar recomendación como leída")
    @PostMapping("/{id}/read")
    public ResponseEntity<RecommendationResponseDto> markRead(@PathVariable Long id) {
        return ResponseEntity.ok(mapper.toDto(recommendationService.markAsRead(id)));
    }

    @Operation(summary = "Eliminar recomendación")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        recommendationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
