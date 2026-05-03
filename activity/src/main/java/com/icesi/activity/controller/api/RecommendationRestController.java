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

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationRestController {

    private final IRecommendationService recommendationService;
    private final RecommendationMapper   mapper;

    @GetMapping("/my")
    public ResponseEntity<List<RecommendationResponseDto>> getMine(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(mapper.toDtoList(recommendationService.findByUser(uid)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecommendationResponseDto> getById(@PathVariable Long id) {
        Recommendation r = recommendationService.findById(id)
                .orElseThrow(() -> new RuntimeException("Recomendación con id " + id + " no encontrada"));
        return ResponseEntity.ok(mapper.toDto(r));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RecommendationResponseDto>> getAll() {
        return ResponseEntity.ok(mapper.toDtoList(recommendationService.findAll()));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<RecommendationResponseDto>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(mapper.toDtoList(recommendationService.findByUser(userId)));
    }

    @GetMapping("/my/unread")
    public ResponseEntity<List<RecommendationResponseDto>> getUnread(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(mapper.toDtoList(recommendationService.findUnreadByUser(uid)));
    }

    @GetMapping("/my/unread/count")
    public ResponseEntity<Map<String, Long>> countUnread(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(Map.of("unread", recommendationService.countUnreadByUser(uid)));
    }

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

    @PostMapping("/{id}/read")
    public ResponseEntity<RecommendationResponseDto> markRead(@PathVariable Long id) {
        return ResponseEntity.ok(mapper.toDto(recommendationService.markAsRead(id)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        recommendationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
