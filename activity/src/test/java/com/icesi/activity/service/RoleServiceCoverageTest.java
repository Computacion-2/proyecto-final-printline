package com.icesi.activity.service;

import com.icesi.activity.model.*;
import com.icesi.activity.repository.*;
import com.icesi.activity.service.impl.PermissionServiceImpl;
import com.icesi.activity.service.impl.RecommendationServiceImpl;
import com.icesi.activity.service.impl.RoleServiceImpl;
import com.icesi.activity.service.impl.SpaceServiceImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RoleServiceImpl – Coverage gap tests")
class RoleServiceCoverageTest {

    @Mock private RoleRepository               roleRepository;
    @Mock private SystemPermissionRepository   permissionRepository;
    @Mock private RolePermissionRepository     rolePermissionRepository;

    @InjectMocks private RoleServiceImpl roleService;

    private Role            role;
    private SystemPermission perm;

    @BeforeEach
    void setUp() {
        perm = new SystemPermission(); perm.setId(1L); perm.setPermissionName("VIEW_USERS");
        perm.setResourceName("USER"); perm.setActionName("READ");
        perm.setRolePermissions(new ArrayList<>());

        role = new Role(); role.setId(1L); role.setName("STUDENT");
        role.setDescription("Estudiante"); role.setActive(true);
        role.setUserRoles(new ArrayList<>());
        role.setRolePermissions(new ArrayList<>());
    }

    // ── createRole — duplicate name branch ───────────────────────────────────
    @Test @DisplayName("❌ createRole con nombre duplicado lanza excepción")
    void createRole_DuplicateName_Throws() {
        when(roleRepository.findByName("STUDENT")).thenReturn(Optional.of(role));

        assertThatThrownBy(() -> roleService.createRole(role, List.of(1L)))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("STUDENT");

        verify(roleRepository, never()).save(any());
    }

    @Test @DisplayName("❌ createRole sin permisos lanza excepción")
    void createRole_NoPermissions_Throws() {
        assertThatThrownBy(() -> roleService.createRole(role, List.of()))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("al menos un permiso");
    }

    @Test @DisplayName("❌ createRole con permiso inexistente lanza excepción")
    void createRole_PermissionNotFound_Throws() {
        when(roleRepository.findByName("STUDENT")).thenReturn(Optional.empty());
        when(roleRepository.save(any())).thenReturn(role);
        when(permissionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> roleService.createRole(role, List.of(99L)))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Permiso no encontrado");
    }

    // ── getActiveRoles ────────────────────────────────────────────────────────
    @Test @DisplayName("✅ getActiveRoles retorna solo roles activos")
    void getActiveRoles_FiltersInactive() {
        Role inactive = new Role(); inactive.setId(2L); inactive.setName("OLD");
        inactive.setActive(false); inactive.setRolePermissions(new ArrayList<>()); inactive.setUserRoles(new ArrayList<>());

        when(roleRepository.findAll()).thenReturn(List.of(role, inactive));

        List<Role> result = roleService.getActiveRoles();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getActive()).isTrue();
    }

    @Test @DisplayName("✅ getActiveRoles retorna vacío si no hay roles activos")
    void getActiveRoles_NoneActive_Empty() {
        role.setActive(false);
        when(roleRepository.findAll()).thenReturn(List.of(role));

        assertThat(roleService.getActiveRoles()).isEmpty();
    }

    // ── getRoleByName ─────────────────────────────────────────────────────────
    @Test @DisplayName("✅ getRoleByName retorna Optional presente")
    void getRoleByName_Found() {
        when(roleRepository.findByName("STUDENT")).thenReturn(Optional.of(role));
        assertThat(roleService.getRoleByName("STUDENT")).isPresent();
    }

    @Test @DisplayName("✅ getRoleByName retorna Optional vacío si no existe")
    void getRoleByName_NotFound() {
        when(roleRepository.findByName("GHOST")).thenReturn(Optional.empty());
        assertThat(roleService.getRoleByName("GHOST")).isEmpty();
    }

    // ── addPermissionToRole — permission already exists branch ────────────────
    @Test @DisplayName("✅ addPermissionToRole no duplica si ya existe la relación")
    void addPermission_AlreadyExists_NoInsert() {
        RolePermission.RolePermissionId existingId = new RolePermission.RolePermissionId(1L, 1L);
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(permissionRepository.findById(1L)).thenReturn(Optional.of(perm));
        when(rolePermissionRepository.existsById(any())).thenReturn(true); // already exists

        Role result = roleService.addPermissionToRole(1L, 1L);

        assertThat(result).isNotNull();
        verify(rolePermissionRepository, never()).save(any()); // must NOT insert again
    }

    @Test @DisplayName("❌ addPermissionToRole con rol inexistente lanza excepción")
    void addPermission_RoleNotFound_Throws() {
        when(roleRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> roleService.addPermissionToRole(99L, 1L))
                .isInstanceOf(RuntimeException.class).hasMessage("Rol no encontrado");
    }

    @Test @DisplayName("❌ addPermissionToRole con permiso inexistente lanza excepción")
    void addPermission_PermNotFound_Throws() {
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(permissionRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> roleService.addPermissionToRole(1L, 99L))
                .isInstanceOf(RuntimeException.class).hasMessage("Permiso no encontrado");
    }

    // ── deleteRolePermanently ─────────────────────────────────────────────────
    @Test @DisplayName("✅ deleteRolePermanently llama deleteById")
    void deleteRolePermanently_CallsRepo() {
        doNothing().when(roleRepository).deleteById(1L);
        roleService.deleteRolePermanently(1L);
        verify(roleRepository).deleteById(1L);
    }

    // ── hasPermissions ────────────────────────────────────────────────────────
    @Test @DisplayName("✅ hasPermissions delega en repositorio — true")
    void hasPermissions_ReturnsTrue() {
        when(roleRepository.existsByRolePermissions_Role_Id(1L)).thenReturn(true);
        assertThat(roleService.hasPermissions(1L)).isTrue();
    }

    @Test @DisplayName("✅ hasPermissions delega en repositorio — false")
    void hasPermissions_ReturnsFalse() {
        when(roleRepository.existsByRolePermissions_Role_Id(1L)).thenReturn(false);
        assertThat(roleService.hasPermissions(1L)).isFalse();
    }
}