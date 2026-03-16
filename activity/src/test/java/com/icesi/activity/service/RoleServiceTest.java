package com.icesi.activity.service;

import com.icesi.activity.model.Role;
import com.icesi.activity.model.SystemPermission;
import com.icesi.activity.model.RolePermission;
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
class RoleServiceTest {

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private SystemPermissionRepository permissionRepository;

    @Mock
    private RolePermissionRepository rolePermissionRepository;

    @InjectMocks
    private RoleServiceImpl roleService;

    private Role role;
    private SystemPermission permission1;
    private SystemPermission permission2;
    private List<Long> permissionIds;

    @BeforeEach
    void setUp() {
        role = new Role();
        role.setId(1L);
        role.setName("TEST_ROLE");
        role.setDescription("Rol de prueba");
        role.setActive(true);

        permission1 = new SystemPermission();
        permission1.setId(1L);
        permission1.setPermissionName("TEST_PERMISSION_1");

        permission2 = new SystemPermission();
        permission2.setId(2L);
        permission2.setPermissionName("TEST_PERMISSION_2");

        permissionIds = Arrays.asList(1L, 2L);
    }

    // ============================================
    // PRUEBAS DE CREACIÓN
    // ============================================

    @Test
    @DisplayName("Crear rol exitosamente con permisos")
    void createRole_Success() {
        // Given
        when(roleRepository.findByName("TEST_ROLE")).thenReturn(Optional.empty());
        when(roleRepository.save(any(Role.class))).thenReturn(role);
        when(permissionRepository.findById(1L)).thenReturn(Optional.of(permission1));
        when(permissionRepository.findById(2L)).thenReturn(Optional.of(permission2));
        when(rolePermissionRepository.save(any(RolePermission.class)))
                .thenReturn(new RolePermission());

        // When
        Role createdRole = roleService.createRole(role, permissionIds);

        // Then
        assertThat(createdRole).isNotNull();
        assertThat(createdRole.getId()).isEqualTo(1L);
        assertThat(createdRole.getName()).isEqualTo("TEST_ROLE");

        verify(roleRepository).findByName("TEST_ROLE");
        verify(roleRepository).save(role);
        verify(permissionRepository, times(2)).findById(anyLong());
        verify(rolePermissionRepository, times(2)).save(any(RolePermission.class));
    }

    @Test
    @DisplayName("Crear rol sin permisos - debe lanzar excepción")
    void createRole_WithoutPermissions_ThrowsException() {
        // Given
        List<Long> emptyPermissions = Arrays.asList();

        // When/Then
        assertThatThrownBy(() -> roleService.createRole(role, emptyPermissions))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("El rol debe tener al menos un permiso");

        verify(roleRepository, never()).save(any(Role.class));
    }

    @Test
    @DisplayName("Crear rol con nombre duplicado - lanza excepción")
    void createRole_DuplicateName_ThrowsException() {
        // Given
        when(roleRepository.findByName("TEST_ROLE")).thenReturn(Optional.of(role));

        // When/Then
        assertThatThrownBy(() -> roleService.createRole(role, permissionIds))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Ya existe un rol con el nombre: TEST_ROLE");

        verify(roleRepository).findByName("TEST_ROLE");
        verify(roleRepository, never()).save(any(Role.class));
    }

    @Test
    @DisplayName("Crear rol con permiso inexistente - lanza excepción")
    void createRole_WithInvalidPermission_ThrowsException() {
        // Given
        when(roleRepository.findByName("TEST_ROLE")).thenReturn(Optional.empty());
        when(roleRepository.save(any(Role.class))).thenReturn(role);
        when(permissionRepository.findById(1L)).thenReturn(Optional.of(permission1));
        when(permissionRepository.findById(99L)).thenReturn(Optional.empty());

        List<Long> invalidPermissionIds = Arrays.asList(1L, 99L);

        // When/Then
        assertThatThrownBy(() -> roleService.createRole(role, invalidPermissionIds))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Permiso no encontrado: 99");

        verify(roleRepository).save(role);
        verify(permissionRepository).findById(1L);
        verify(permissionRepository).findById(99L);
        verify(rolePermissionRepository, never()).save(any(RolePermission.class));
    }

    // ============================================
    // PRUEBAS DE CONSULTA
    // ============================================

    @Test
    @DisplayName("Obtener rol por ID existente")
    void getRoleById_ExistingId_ReturnsRole() {
        // Given
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));

        // When
        Optional<Role> foundRole = roleService.getRoleById(1L);

        // Then
        assertThat(foundRole).isPresent();
        assertThat(foundRole.get().getId()).isEqualTo(1L);
        assertThat(foundRole.get().getName()).isEqualTo("TEST_ROLE");

        verify(roleRepository).findById(1L);
    }

    @Test
    @DisplayName("Obtener rol por ID inexistente - retorna vacío")
    void getRoleById_NonExistingId_ReturnsEmpty() {
        // Given
        when(roleRepository.findById(99L)).thenReturn(Optional.empty());

        // When
        Optional<Role> foundRole = roleService.getRoleById(99L);

        // Then
        assertThat(foundRole).isEmpty();

        verify(roleRepository).findById(99L);
    }

    @Test
    @DisplayName("Obtener rol por nombre existente")
    void getRoleByName_ExistingName_ReturnsRole() {
        // Given
        when(roleRepository.findByName("TEST_ROLE")).thenReturn(Optional.of(role));

        // When
        Optional<Role> foundRole = roleService.getRoleByName("TEST_ROLE");

        // Then
        assertThat(foundRole).isPresent();
        assertThat(foundRole.get().getName()).isEqualTo("TEST_ROLE");

        verify(roleRepository).findByName("TEST_ROLE");
    }

    @Test
    @DisplayName("Obtener todos los roles")
    void getAllRoles_ReturnsList() {
        // Given
        Role role2 = new Role();
        role2.setId(2L);
        role2.setName("ROLE2");

        when(roleRepository.findAll()).thenReturn(Arrays.asList(role, role2));

        // When
        List<Role> roles = roleService.getAllRoles();

        // Then
        assertThat(roles).hasSize(2);
        assertThat(roles).extracting(Role::getName)
                .containsExactly("TEST_ROLE", "ROLE2");

        verify(roleRepository).findAll();
    }

    @Test
    @DisplayName("Obtener permisos de un rol")
    void getPermissionsByRole_Success() {
        // Given
        RolePermission rp1 = new RolePermission();
        rp1.setPermission(permission1);

        RolePermission rp2 = new RolePermission();
        rp2.setPermission(permission2);

        role.setRolePermissions(Arrays.asList(rp1, rp2));

        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));

        // When
        List<SystemPermission> permissions = roleService.getPermissionsByRole(1L);

        // Then
        assertThat(permissions).hasSize(2);
        assertThat(permissions).extracting(SystemPermission::getPermissionName)
                .containsExactly("TEST_PERMISSION_1", "TEST_PERMISSION_2");

        verify(roleRepository).findById(1L);
    }

    // ============================================
    // PRUEBAS DE ACTUALIZACIÓN
    // ============================================

    @Test
    @DisplayName("Actualizar rol exitosamente")
    void updateRole_Success() {
        // Given
        Role updatedDetails = new Role();
        updatedDetails.setDescription("Nueva descripción");

        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(roleRepository.save(any(Role.class))).thenReturn(role);

        // When
        Role updatedRole = roleService.updateRole(1L, updatedDetails);

        // Then
        assertThat(updatedRole).isNotNull();
        assertThat(updatedRole.getDescription()).isEqualTo("Nueva descripción");

        verify(roleRepository).findById(1L);
        verify(roleRepository).save(role);
    }

    @Test
    @DisplayName("Actualizar rol inexistente - lanza excepción")
    void updateRole_NonExistingRole_ThrowsException() {
        // Given
        when(roleRepository.findById(99L)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> roleService.updateRole(99L, new Role()))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Rol no encontrado");

        verify(roleRepository).findById(99L);
        verify(roleRepository, never()).save(any(Role.class));
    }

    @Test
    @DisplayName("Agregar permiso a rol exitosamente")
    void addPermissionToRole_Success() {
        // Given
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(permissionRepository.findById(1L)).thenReturn(Optional.of(permission1));
        when(rolePermissionRepository.save(any(RolePermission.class)))
                .thenReturn(new RolePermission());

        // When
        Role result = roleService.addPermissionToRole(1L, 1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);

        verify(rolePermissionRepository).save(any(RolePermission.class));
    }

    // ============================================
    // PRUEBAS DE ELIMINACIÓN/DESACTIVACIÓN
    // ============================================

    @Test
    @DisplayName("Desactivar rol exitosamente")
    void deactivateRole_Success() {
        // Given
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(roleRepository.save(any(Role.class))).thenReturn(role);

        // When
        roleService.deactivateRole(1L);

        // Then
        assertThat(role.getActive()).isFalse();

        verify(roleRepository).findById(1L);
        verify(roleRepository).save(role);
    }

    @Test
    @DisplayName("Desactivar rol inexistente - lanza excepción")
    void deactivateRole_NonExistingRole_ThrowsException() {
        // Given
        when(roleRepository.findById(99L)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> roleService.deactivateRole(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Rol no encontrado");

        verify(roleRepository).findById(99L);
        verify(roleRepository, never()).save(any(Role.class));
    }

    @Test
    @DisplayName("Remover permiso de rol exitosamente")
    void removePermissionFromRole_Success() {
        // Given
        doNothing().when(rolePermissionRepository).deleteById(any());

        // When
        roleService.removePermissionFromRole(1L, 1L);

        // Then
        verify(rolePermissionRepository).deleteById(any(RolePermission.RolePermissionId.class));
    }
}