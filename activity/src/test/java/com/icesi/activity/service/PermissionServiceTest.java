package com.icesi.activity.service;

import com.icesi.activity.model.SystemPermission;
import com.icesi.activity.repository.SystemPermissionRepository;
import com.icesi.activity.service.impl.PermissionServiceImpl;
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
class PermissionServiceTest {

    @Mock
    private SystemPermissionRepository permissionRepository;

    @InjectMocks
    private PermissionServiceImpl permissionService;

    private SystemPermission permission;

    @BeforeEach
    void setUp() {
        permission = new SystemPermission();
        permission.setId(1L);
        permission.setPermissionName("TEST_PERMISSION");
        permission.setResourceName("TEST_RESOURCE");
        permission.setActionName("TEST_ACTION");
        permission.setDescriptionText("Permiso de prueba");
    }

    // ============================================
    // PRUEBAS DE CREACIÓN
    // ============================================

    @Test
    @DisplayName("Crear permiso exitosamente")
    void createPermission_Success() {
        // Given
        when(permissionRepository.findByPermissionName("TEST_PERMISSION"))
                .thenReturn(Optional.empty());
        when(permissionRepository.save(any(SystemPermission.class)))
                .thenReturn(permission);

        // When
        SystemPermission createdPermission = permissionService.createPermission(permission);

        // Then
        assertThat(createdPermission).isNotNull();
        assertThat(createdPermission.getId()).isEqualTo(1L);
        assertThat(createdPermission.getPermissionName()).isEqualTo("TEST_PERMISSION");
        assertThat(createdPermission.getResourceName()).isEqualTo("TEST_RESOURCE");
        assertThat(createdPermission.getActionName()).isEqualTo("TEST_ACTION");

        verify(permissionRepository).findByPermissionName("TEST_PERMISSION");
        verify(permissionRepository).save(permission);
    }

    @Test
    @DisplayName("Crear permiso con nombre duplicado - lanza excepción")
    void createPermission_DuplicateName_ThrowsException() {
        // Given
        when(permissionRepository.findByPermissionName("TEST_PERMISSION"))
                .thenReturn(Optional.of(permission));

        // When/Then
        assertThatThrownBy(() -> permissionService.createPermission(permission))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Ya existe un permiso con el nombre: TEST_PERMISSION");

        verify(permissionRepository).findByPermissionName("TEST_PERMISSION");
        verify(permissionRepository, never()).save(any(SystemPermission.class));
    }

    // ============================================
    // PRUEBAS DE CONSULTA
    // ============================================

    @Test
    @DisplayName("Obtener permiso por ID existente")
    void getPermissionById_ExistingId_ReturnsPermission() {
        // Given
        when(permissionRepository.findById(1L)).thenReturn(Optional.of(permission));

        // When
        Optional<SystemPermission> foundPermission = permissionService.getPermissionById(1L);

        // Then
        assertThat(foundPermission).isPresent();
        assertThat(foundPermission.get().getId()).isEqualTo(1L);
        assertThat(foundPermission.get().getPermissionName()).isEqualTo("TEST_PERMISSION");

        verify(permissionRepository).findById(1L);
    }

    @Test
    @DisplayName("Obtener permiso por ID inexistente - retorna vacío")
    void getPermissionById_NonExistingId_ReturnsEmpty() {
        // Given
        when(permissionRepository.findById(99L)).thenReturn(Optional.empty());

        // When
        Optional<SystemPermission> foundPermission = permissionService.getPermissionById(99L);

        // Then
        assertThat(foundPermission).isEmpty();

        verify(permissionRepository).findById(99L);
    }

    @Test
    @DisplayName("Obtener permiso por nombre existente")
    void getPermissionByName_ExistingName_ReturnsPermission() {
        // Given
        when(permissionRepository.findByPermissionName("TEST_PERMISSION"))
                .thenReturn(Optional.of(permission));

        // When
        Optional<SystemPermission> foundPermission =
                permissionService.getPermissionByName("TEST_PERMISSION");

        // Then
        assertThat(foundPermission).isPresent();
        assertThat(foundPermission.get().getPermissionName()).isEqualTo("TEST_PERMISSION");

        verify(permissionRepository).findByPermissionName("TEST_PERMISSION");
    }

    @Test
    @DisplayName("Obtener todos los permisos")
    void getAllPermissions_ReturnsList() {
        // Given
        SystemPermission permission2 = new SystemPermission();
        permission2.setId(2L);
        permission2.setPermissionName("PERMISSION2");

        when(permissionRepository.findAll()).thenReturn(Arrays.asList(permission, permission2));

        // When
        List<SystemPermission> permissions = permissionService.getAllPermissions();

        // Then
        assertThat(permissions).hasSize(2);
        assertThat(permissions).extracting(SystemPermission::getPermissionName)
                .containsExactly("TEST_PERMISSION", "PERMISSION2");

        verify(permissionRepository).findAll();
    }

    // ============================================
    // PRUEBAS DE ACTUALIZACIÓN
    // ============================================

    @Test
    @DisplayName("Actualizar permiso exitosamente")
    void updatePermission_Success() {
        // Given
        SystemPermission updatedDetails = new SystemPermission();
        updatedDetails.setDescriptionText("Nueva descripción");

        when(permissionRepository.findById(1L)).thenReturn(Optional.of(permission));
        when(permissionRepository.save(any(SystemPermission.class))).thenReturn(permission);

        // When
        SystemPermission updatedPermission = permissionService.updatePermission(1L, updatedDetails);

        // Then
        assertThat(updatedPermission).isNotNull();
        assertThat(updatedPermission.getDescriptionText()).isEqualTo("Nueva descripción");

        verify(permissionRepository).findById(1L);
        verify(permissionRepository).save(permission);
    }

    @Test
    @DisplayName("Actualizar permiso inexistente - lanza excepción")
    void updatePermission_NonExistingPermission_ThrowsException() {
        // Given
        when(permissionRepository.findById(99L)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> permissionService.updatePermission(99L, new SystemPermission()))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Permiso no encontrado");

        verify(permissionRepository).findById(99L);
        verify(permissionRepository, never()).save(any(SystemPermission.class));
    }

    // ============================================
    // PRUEBAS DE ELIMINACIÓN
    // ============================================

    @Test
    @DisplayName("Eliminar permiso exitosamente")
    void deletePermission_Success() {
        // Given
        doNothing().when(permissionRepository).deleteById(1L);

        // When
        permissionService.deletePermission(1L);

        // Then
        verify(permissionRepository).deleteById(1L);
    }
}