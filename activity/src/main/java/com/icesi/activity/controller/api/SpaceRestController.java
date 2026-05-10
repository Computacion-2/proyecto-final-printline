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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Espacios", description = "Espacios físicos del campus — lectura pública, administración ADMIN")
@RestController
@RequestMapping("/api/spaces")
@RequiredArgsConstructor
public class SpaceRestController {

    private final ISpaceService spaceService;
    private final SpaceMapper   spaceMapper;

    @Operation(summary = "Listar espacios", description = "Filtrar por ?type= o ?openAccess=true. Acceso público.")
    @GetMapping
    public ResponseEntity<List<SpaceResponseDto>> getAll(
            @RequestParam(required = false) String type,
            @RequestParam(required = false, defaultValue = "false") boolean openAccess) {
        var list = openAccess ? spaceService.findOpenAccess()
                : (type != null ? spaceService.findByType(type) : spaceService.findActive());
        return ResponseEntity.ok(spaceMapper.toDtoList(list));
    }

    @Operation(summary = "Obtener espacio por ID", description = "Acceso público.")
    @GetMapping("/{id}")
    public ResponseEntity<SpaceResponseDto> getById(@PathVariable Long id) {
        Space s = spaceService.findById(id)
                .orElseThrow(() -> new RuntimeException("Espacio con id " + id + " no encontrado"));
        return ResponseEntity.ok(spaceMapper.toDto(s));
    }

    @Operation(summary = "Crear espacio")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SpaceResponseDto> create(@Valid @RequestBody SpaceCreateDto dto) {
        Space saved = spaceService.create(spaceMapper.toEntity(dto));
        return ResponseEntity.status(HttpStatus.CREATED).body(spaceMapper.toDto(saved));
    }

    @Operation(summary = "Actualizar espacio")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SpaceResponseDto> update(@PathVariable Long id,
                                                   @RequestBody SpaceCreateDto dto) {
        Space patch = spaceMapper.toEntity(dto);
        return ResponseEntity.ok(spaceMapper.toDto(spaceService.update(id, patch)));
    }

    @Operation(summary = "Eliminar espacio")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        spaceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}