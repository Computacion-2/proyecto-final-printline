package com.icesi.activity.controller.api;

import com.icesi.activity.dto.*;
import com.icesi.activity.mapper.PermissionMapper;
import com.icesi.activity.mapper.RoleMapper;
import com.icesi.activity.model.Role;
import com.icesi.activity.service.IRoleService;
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

@Tag(name = "Roles", description = "Gestión de roles del sistema — solo ADMIN")
@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class RoleRestController {

    private final IRoleService      roleService;
    private final RoleMapper        roleMapper;
    private final PermissionMapper  permissionMapper;

    /** GET /api/roles */
    @Operation(summary = "Listar todos los roles")
    @GetMapping
    public ResponseEntity<List<RoleResponseDto>> getAll() {
        return ResponseEntity.ok(roleMapper.toDtoList(roleService.getAllRoles()));
    }

    /** GET /api/roles/{id} */
    @Operation(summary = "Obtener rol por ID")
    @GetMapping("/{id}")
    public ResponseEntity<RoleResponseDto> getById(@PathVariable Long id) {
        Role role = roleService.getRoleById(id)
                .orElseThrow(() -> new RuntimeException("Rol con id " + id + " no encontrado"));
        return ResponseEntity.ok(roleMapper.toDto(role));
    }

    /** GET /api/roles/name/{name} */
    @Operation(summary = "Obtener rol por nombre")
    @GetMapping("/name/{name}")
    public ResponseEntity<RoleResponseDto> getByName(@PathVariable String name) {
        Role role = roleService.getRoleByName(name)
                .orElseThrow(() -> new RuntimeException("Rol '" + name + "' no encontrado"));
        return ResponseEntity.ok(roleMapper.toDto(role));
    }

    /** POST /api/roles */
    @Operation(summary = "Crear rol")
    @PostMapping
    public ResponseEntity<RoleResponseDto> create(@Valid @RequestBody RoleCreateDto dto) {
        Role role = roleMapper.toEntity(dto);
        Role saved = roleService.createRole(role, dto.getPermissionIds());
        return ResponseEntity.status(HttpStatus.CREATED).body(roleMapper.toDto(saved));
    }

    /** PUT /api/roles/{id} */
    @Operation(summary = "Actualizar descripción de rol")
    @PutMapping("/{id}")
    public ResponseEntity<RoleResponseDto> update(@PathVariable Long id,
                                                  @RequestBody RoleUpdateDto dto) {
        Role patch = new Role();
        patch.setDescription(dto.getDescription());
        return ResponseEntity.ok(roleMapper.toDto(roleService.updateRole(id, patch)));
    }

    /** DELETE /api/roles/{id} — soft deactivate */
    @Operation(summary = "Desactivar rol (soft delete)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        roleService.deactivateRole(id);
        return ResponseEntity.noContent().build();
    }

    /** GET /api/roles/{id}/permissions */
    @Operation(summary = "Listar permisos de un rol")
    @GetMapping("/{id}/permissions")
    public ResponseEntity<List<PermissionResponseDto>> getPermissions(@PathVariable Long id) {
        return ResponseEntity.ok(permissionMapper.toDtoList(roleService.getPermissionsByRole(id)));
    }

    /** POST /api/roles/{roleId}/permissions/{permId} */
    @Operation(summary = "Añadir permiso a rol")
    @PostMapping("/{roleId}/permissions/{permId}")
    public ResponseEntity<RoleResponseDto> addPermission(@PathVariable Long roleId,
                                                         @PathVariable Long permId) {
        return ResponseEntity.ok(roleMapper.toDto(roleService.addPermissionToRole(roleId, permId)));
    }

    /** DELETE /api/roles/{roleId}/permissions/{permId} */
    @Operation(summary = "Quitar permiso de rol")
    @DeleteMapping("/{roleId}/permissions/{permId}")
    public ResponseEntity<Void> removePermission(@PathVariable Long roleId,
                                                 @PathVariable Long permId) {
        roleService.removePermissionFromRole(roleId, permId);
        return ResponseEntity.noContent().build();
    }

    /** GET /api/roles/active */
    @Operation(summary = "Listar roles activos")
    @GetMapping("/active")
    public ResponseEntity<List<RoleResponseDto>> getActive() {
        return ResponseEntity.ok(roleMapper.toDtoList(roleService.getActiveRoles()));
    }
}