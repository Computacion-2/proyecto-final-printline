package com.icesi.activity.service;

import com.icesi.activity.model.Role;
import com.icesi.activity.model.SystemPermission;
import com.icesi.activity.repository.RoleRepository;
import com.icesi.activity.repository.SystemPermissionRepository;
import com.icesi.activity.repository.RolePermissionRepository;
import com.icesi.activity.service.impl.RoleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoleServiceEdgeCasesTest {

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private SystemPermissionRepository permissionRepository;

    @Mock
    private RolePermissionRepository rolePermissionRepository;

    @InjectMocks
    private RoleServiceImpl roleService;

    private Role role;
    private SystemPermission permission;

    @BeforeEach
    void setUp() {
        role = new Role();
        role.setId(1L);
        role.setName("TEST_ROLE");
        role.setActive(true);

        permission = new SystemPermission();
        permission.setId(1L);
        permission.setPermissionName("TEST_PERMISSION");
    }

    @Test
    @DisplayName("Obtener permisos de rol inexistente - retorna lista vacía")
    void getPermissionsByRole_NonExistingRole_ReturnsEmptyList() {
        // Given
        when(rolePermissionRepository.findPermissionsByRoleId(99L)).thenReturn(List.of());

        // When
        List<SystemPermission> result = roleService.getPermissionsByRole(99L);

        // Then
        assertThat(result).isEmpty();
        verify(rolePermissionRepository).findPermissionsByRoleId(99L);
        verify(roleRepository, never()).findById(99L);
    }

    @Test
    @DisplayName("Agregar permiso a rol - rol inexistente - lanza excepción")
    void addPermissionToRole_RoleNotFound_ThrowsException() {
        // Given
        when(roleRepository.findById(99L)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> roleService.addPermissionToRole(99L, 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Rol no encontrado");

        verify(permissionRepository, never()).findById(anyLong());
    }

    @Test
    @DisplayName("Agregar permiso a rol - permiso inexistente - lanza excepción")
    void addPermissionToRole_PermissionNotFound_ThrowsException() {
        // Given
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(permissionRepository.findById(99L)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> roleService.addPermissionToRole(1L, 99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Permiso no encontrado");

        verify(rolePermissionRepository, never()).save(any());
    }

    @Test
    @DisplayName("Remover permiso de rol inexistente - lanza excepción")
    void removePermissionFromRole_NonExisting_ThrowsException() {
        // Given
        // Simular que la asignación NO existe en la base de datos
        when(rolePermissionRepository.existsById(any())).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> roleService.removePermissionFromRole(1L, 99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("La asignación de permiso no existe");

        // Verificar que NO se intentó eliminar
        verify(rolePermissionRepository, never()).deleteById(any());
        verify(rolePermissionRepository, never()).deleteByRoleIdAndPermissionId(any(), any());
    }

    @Test
    @DisplayName("Actualizar rol con nombre nulo - debe funcionar")
    void updateRole_WithNullName_Works() {
        // Given
        Role updatedDetails = new Role();
        updatedDetails.setName(null);
        updatedDetails.setDescription("Descripción actualizada");

        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(roleRepository.save(any(Role.class))).thenReturn(role);

        // When
        Role updatedRole = roleService.updateRole(1L, updatedDetails);

        // Then
        assertThat(updatedRole.getDescription()).isEqualTo("Descripción actualizada");
        verify(roleRepository).save(role);
    }
}