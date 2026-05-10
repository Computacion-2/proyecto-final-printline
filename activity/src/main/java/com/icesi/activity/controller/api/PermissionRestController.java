package com.icesi.activity.controller.api;

import com.icesi.activity.dto.*;
import com.icesi.activity.mapper.PermissionMapper;
import com.icesi.activity.model.SystemPermission;
import com.icesi.activity.service.IPermissionService;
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

@Tag(name = "Permisos", description = "Gestión de permisos del sistema — solo ADMIN")
@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class PermissionRestController {

    private final IPermissionService permissionService;
    private final PermissionMapper   permissionMapper;

    /** GET /api/permissions */
    @Operation(summary = "Listar todos los permisos")
    @GetMapping
    public ResponseEntity<List<PermissionResponseDto>> getAll() {
        return ResponseEntity.ok(permissionMapper.toDtoList(permissionService.getAllPermissions()));
    }

    /** GET /api/permissions/{id} */
    @Operation(summary = "Obtener permiso por ID")
    @GetMapping("/{id}")
    public ResponseEntity<PermissionResponseDto> getById(@PathVariable Long id) {
        SystemPermission p = permissionService.getPermissionById(id)
                .orElseThrow(() -> new RuntimeException("Permiso con id " + id + " no encontrado"));
        return ResponseEntity.ok(permissionMapper.toDto(p));
    }

    /** GET /api/permissions/name/{name} */
    @Operation(summary = "Obtener permiso por nombre")
    @GetMapping("/name/{name}")
    public ResponseEntity<PermissionResponseDto> getByName(@PathVariable String name) {
        SystemPermission p = permissionService.getPermissionByName(name)
                .orElseThrow(() -> new RuntimeException("Permiso '" + name + "' no encontrado"));
        return ResponseEntity.ok(permissionMapper.toDto(p));
    }

    /** POST /api/permissions */
    @Operation(summary = "Crear permiso")
    @PostMapping
    public ResponseEntity<PermissionResponseDto> create(@Valid @RequestBody PermissionCreateDto dto) {
        SystemPermission entity = permissionMapper.toEntity(dto);
        SystemPermission saved  = permissionService.createPermission(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(permissionMapper.toDto(saved));
    }

    /** PUT /api/permissions/{id} */
    @Operation(summary = "Actualizar permiso")
    @PutMapping("/{id}")
    public ResponseEntity<PermissionResponseDto> update(@PathVariable Long id,
                                                        @RequestBody PermissionCreateDto dto) {
        SystemPermission patch = permissionMapper.toEntity(dto);
        SystemPermission updated = permissionService.updatePermission(id, patch);
        return ResponseEntity.ok(permissionMapper.toDto(updated));
    }

    /** DELETE /api/permissions/{id} */
    @Operation(summary = "Eliminar permiso")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        permissionService.deletePermission(id);
        return ResponseEntity.noContent().build();
    }

    /** GET /api/permissions/resource/{resource} */
    @Operation(summary = "Listar permisos por recurso")
    @GetMapping("/resource/{resource}")
    public ResponseEntity<List<PermissionResponseDto>> getByResource(@PathVariable String resource) {
        return ResponseEntity.ok(permissionMapper.toDtoList(permissionService.getPermissionsByResource(resource)));
    }

    /** GET /api/permissions/action/{action} */
    @Operation(summary = "Listar permisos por acción")
    @GetMapping("/action/{action}")
    public ResponseEntity<List<PermissionResponseDto>> getByAction(@PathVariable String action) {
        return ResponseEntity.ok(permissionMapper.toDtoList(permissionService.getPermissionsByAction(action)));
    }
}