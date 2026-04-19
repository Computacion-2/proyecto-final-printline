package com.icesi.activity.service;

import com.icesi.activity.model.*;
import com.icesi.activity.repository.*;
import com.icesi.activity.service.impl.PermissionServiceImpl;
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
@DisplayName("PermissionServiceImpl – Coverage gap tests")
class PermissionServiceCoverageTest {

    @Mock private SystemPermissionRepository permissionRepository;
    @InjectMocks private PermissionServiceImpl permissionService;

    private SystemPermission perm;

    @BeforeEach
    void setUp() {
        perm = new SystemPermission(); perm.setId(1L);
        perm.setPermissionName("VIEW_EXERCISES");
        perm.setResourceName("EXERCISE"); perm.setActionName("READ");
        perm.setDescriptionText("Ver ejercicios");
        perm.setRolePermissions(new ArrayList<>());
    }

    // ── getPermissionsByResource —───────────────────────
    @Test @DisplayName("✅ getPermissionsByResource filtra por recurso")
    void getPermissionsByResource_FiltersCorrectly() {
        SystemPermission other = new SystemPermission(); other.setId(2L);
        other.setPermissionName("VIEW_USERS"); other.setResourceName("USER"); other.setActionName("READ");
        other.setRolePermissions(new ArrayList<>());

        when(permissionRepository.findAll()).thenReturn(List.of(perm, other));

        List<SystemPermission> result = permissionService.getPermissionsByResource("EXERCISE");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getResourceName()).isEqualTo("EXERCISE");
    }

    @Test @DisplayName("✅ getPermissionsByResource retorna vacío si ninguno coincide")
    void getPermissionsByResource_NoneMatch_Empty() {
        when(permissionRepository.findAll()).thenReturn(List.of(perm));

        List<SystemPermission> result = permissionService.getPermissionsByResource("GHOST");

        assertThat(result).isEmpty();
    }

    // ── getPermissionsByAction ────────────────────────────────────────────────
    @Test @DisplayName("✅ getPermissionsByAction filtra por acción")
    void getPermissionsByAction_FiltersCorrectly() {
        SystemPermission createPerm = new SystemPermission(); createPerm.setId(3L);
        createPerm.setPermissionName("CREATE_EXERCISE"); createPerm.setResourceName("EXERCISE");
        createPerm.setActionName("CREATE"); createPerm.setRolePermissions(new ArrayList<>());

        when(permissionRepository.findAll()).thenReturn(List.of(perm, createPerm));

        List<SystemPermission> result = permissionService.getPermissionsByAction("READ");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getActionName()).isEqualTo("READ");
    }

    // ── updatePermission — not found branch ───────────────────────────────────
    @Test @DisplayName("❌ updatePermission con id inexistente lanza excepción")
    void updatePermission_NotFound_Throws() {
        when(permissionRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> permissionService.updatePermission(99L, new SystemPermission()))
                .isInstanceOf(RuntimeException.class).hasMessage("Permiso no encontrado");
    }

    @Test @DisplayName("✅ updatePermission actualiza la descripción")
    void updatePermission_Success() {
        SystemPermission details = new SystemPermission();
        details.setDescriptionText("Nueva descripción");

        when(permissionRepository.findById(1L)).thenReturn(Optional.of(perm));
        when(permissionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SystemPermission result = permissionService.updatePermission(1L, details);

        assertThat(result.getDescriptionText()).isEqualTo("Nueva descripción");
    }

    // ── getPermissionByName ───────────────────────────────────────────────────
    @Test @DisplayName("✅ getPermissionByName retorna Optional vacío si no existe")
    void getPermissionByName_NotFound() {
        when(permissionRepository.findByPermissionName("GHOST")).thenReturn(Optional.empty());
        assertThat(permissionService.getPermissionByName("GHOST")).isEmpty();
    }

    // ── getPermissionById ─────────────────────────────────────────────────────
    @Test @DisplayName("✅ getPermissionById retorna el permiso")
    void getPermissionById_Found() {
        when(permissionRepository.findById(1L)).thenReturn(Optional.of(perm));
        assertThat(permissionService.getPermissionById(1L)).isPresent();
    }

    @Test @DisplayName("✅ getAllPermissions retorna todos")
    void getAllPermissions_ReturnsList() {
        when(permissionRepository.findAll()).thenReturn(List.of(perm));
        assertThat(permissionService.getAllPermissions()).hasSize(1);
    }
}
