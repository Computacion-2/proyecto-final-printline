package com.icesi.activity.controller.api;

import com.icesi.activity.dto.*;
import com.icesi.activity.mapper.SpaceMapper;
import com.icesi.activity.model.Space;
import com.icesi.activity.service.ISpaceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/spaces")
@RequiredArgsConstructor
public class SpaceRestController {

    private final ISpaceService spaceService;
    private final SpaceMapper   spaceMapper;

    @GetMapping
    public ResponseEntity<List<SpaceResponseDto>> getAll(
            @RequestParam(required = false) String type,
            @RequestParam(required = false, defaultValue = "false") boolean openAccess) {
        var list = openAccess ? spaceService.findOpenAccess()
                : (type != null ? spaceService.findByType(type) : spaceService.findActive());
        return ResponseEntity.ok(spaceMapper.toDtoList(list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SpaceResponseDto> getById(@PathVariable Long id) {
        Space s = spaceService.findById(id)
                .orElseThrow(() -> new RuntimeException("Espacio con id " + id + " no encontrado"));
        return ResponseEntity.ok(spaceMapper.toDto(s));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SpaceResponseDto> create(@Valid @RequestBody SpaceCreateDto dto) {
        Space saved = spaceService.create(spaceMapper.toEntity(dto));
        return ResponseEntity.status(HttpStatus.CREATED).body(spaceMapper.toDto(saved));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SpaceResponseDto> update(@PathVariable Long id,
                                                   @RequestBody SpaceCreateDto dto) {
        Space patch = spaceMapper.toEntity(dto);
        return ResponseEntity.ok(spaceMapper.toDto(spaceService.update(id, patch)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        spaceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}