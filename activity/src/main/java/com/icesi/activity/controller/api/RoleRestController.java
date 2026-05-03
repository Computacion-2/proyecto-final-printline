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

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class RoleRestController {

    private final IRoleService      roleService;
    private final RoleMapper        roleMapper;
    private final PermissionMapper  permissionMapper;

    /** GET /api/roles */
    @GetMapping
    public ResponseEntity<List<RoleResponseDto>> getAll() {
        return ResponseEntity.ok(roleMapper.toDtoList(roleService.getAllRoles()));
    }

    /** GET /api/roles/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<RoleResponseDto> getById(@PathVariable Long id) {
        Role role = roleService.getRoleById(id)
                .orElseThrow(() -> new RuntimeException("Rol con id " + id + " no encontrado"));
        return ResponseEntity.ok(roleMapper.toDto(role));
    }

    /** GET /api/roles/name/{name} */
    @GetMapping("/name/{name}")
    public ResponseEntity<RoleResponseDto> getByName(@PathVariable String name) {
        Role role = roleService.getRoleByName(name)
                .orElseThrow(() -> new RuntimeException("Rol '" + name + "' no encontrado"));
        return ResponseEntity.ok(roleMapper.toDto(role));
    }

    /** POST /api/roles */
    @PostMapping
    public ResponseEntity<RoleResponseDto> create(@Valid @RequestBody RoleCreateDto dto) {
        Role role = roleMapper.toEntity(dto);
        Role saved = roleService.createRole(role, dto.getPermissionIds());
        return ResponseEntity.status(HttpStatus.CREATED).body(roleMapper.toDto(saved));
    }

    /** PUT /api/roles/{id} */
    @PutMapping("/{id}")
    public ResponseEntity<RoleResponseDto> update(@PathVariable Long id,
                                                  @RequestBody RoleUpdateDto dto) {
        Role patch = new Role();
        patch.setDescription(dto.getDescription());
        return ResponseEntity.ok(roleMapper.toDto(roleService.updateRole(id, patch)));
    }

    /** DELETE /api/roles/{id} — soft deactivate */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        roleService.deactivateRole(id);
        return ResponseEntity.noContent().build();
    }

    /** GET /api/roles/{id}/permissions */
    @GetMapping("/{id}/permissions")
    public ResponseEntity<List<PermissionResponseDto>> getPermissions(@PathVariable Long id) {
        return ResponseEntity.ok(permissionMapper.toDtoList(roleService.getPermissionsByRole(id)));
    }

    /** POST /api/roles/{roleId}/permissions/{permId} */
    @PostMapping("/{roleId}/permissions/{permId}")
    public ResponseEntity<RoleResponseDto> addPermission(@PathVariable Long roleId,
                                                         @PathVariable Long permId) {
        return ResponseEntity.ok(roleMapper.toDto(roleService.addPermissionToRole(roleId, permId)));
    }

    /** DELETE /api/roles/{roleId}/permissions/{permId} */
    @DeleteMapping("/{roleId}/permissions/{permId}")
    public ResponseEntity<Void> removePermission(@PathVariable Long roleId,
                                                 @PathVariable Long permId) {
        roleService.removePermissionFromRole(roleId, permId);
        return ResponseEntity.noContent().build();
    }

    /** GET /api/roles/active */
    @GetMapping("/active")
    public ResponseEntity<List<RoleResponseDto>> getActive() {
        return ResponseEntity.ok(roleMapper.toDtoList(roleService.getActiveRoles()));
    }
}