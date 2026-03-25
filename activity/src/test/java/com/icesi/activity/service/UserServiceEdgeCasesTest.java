package com.icesi.activity.service;

import com.icesi.activity.model.Role;
import com.icesi.activity.model.User;
import com.icesi.activity.model.UserRole;
import com.icesi.activity.repository.RoleRepository;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.repository.UserRoleRepository;
import com.icesi.activity.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceEdgeCasesTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserRoleRepository userRoleRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;
    private Role role;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("test@icesi.edu.co");
        user.setName("Test User");
        user.setActive(true);
        user.setRegistrationDate(LocalDateTime.now());

        role = new Role();
        role.setId(1L);
        role.setName("STUDENT");
        role.setActive(true);
    }

    @Test
    @DisplayName("Crear usuario con email nulo - manejo de excepción")
    void createUser_NullEmail_ThrowsException() {
        // Given
        user.setEmail(null);
        when(userRepository.existsByEmail(null)).thenThrow(new RuntimeException("Email no puede ser nulo"));

        // When/Then
        assertThatThrownBy(() -> userService.createUser(user, "STUDENT"))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("Asignar rol a usuario - rol ya activo - lanza excepción")
    void assignRoleToUser_RoleAlreadyActive_ThrowsException() {
        // Given
        UserRole activeUserRole = new UserRole();
        activeUserRole.setId(new UserRole.UserRoleId(1L, 1L));
        activeUserRole.setIsActive(true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(userRoleRepository.findById(any(UserRole.UserRoleId.class)))
                .thenReturn(Optional.of(activeUserRole));

        // When/Then
        assertThatThrownBy(() -> userService.assignRoleToUser(1L, 1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("El usuario ya tiene este rol activo");

        verify(userRoleRepository, never()).save(any(UserRole.class));
    }

    @Test
    @DisplayName("Verificar rol en usuario inexistente - retorna false")
    void hasRole_UserNotFound_ReturnsFalse() {
        // Given
        when(userRepository.existsByUserRoles_User_IdAndUserRoles_Role_NameAndUserRoles_IsActiveTrue(99L, "STUDENT")).thenReturn(false);

        // When
        boolean hasRole = userService.hasRole(99L, "STUDENT");

        // Then
        assertThat(hasRole).isFalse();
        verify(userRepository).existsByUserRoles_User_IdAndUserRoles_Role_NameAndUserRoles_IsActiveTrue(99L, "STUDENT");
    }

}
