package com.icesi.activity.service;

import com.icesi.activity.model.Role;
import com.icesi.activity.model.User;
import com.icesi.activity.model.UserRole;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.repository.RoleRepository;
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
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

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
    private UserRole userRole;

    @BeforeEach
    void setUp() {
        // Configurar datos de prueba
        user = new User();
        user.setId(1L);
        user.setEmail("test@icesi.edu.co");
        user.setName("Test User");
        user.setPasswordHash("password123");
        user.setActive(true);
        user.setRegistrationDate(LocalDateTime.now());

        role = new Role();
        role.setId(1L);
        role.setName("STUDENT");
        role.setDescription("Estudiante");
        role.setActive(true);

        userRole = new UserRole();
        userRole.setId(new UserRole.UserRoleId(user.getId(), role.getId()));
        userRole.setUser(user);
        userRole.setRole(role);
        userRole.setAssignedDate(LocalDateTime.now());
        userRole.setIsActive(true);
    }

    // ============================================
    // PRUEBAS DE CREACIÓN
    // ============================================

    @Test
    @DisplayName("Crear usuario exitosamente con rol")
    void createUser_Success() {
        // Given
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(false);
        when(roleRepository.findByName("STUDENT")).thenReturn(Optional.of(role));
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(userRoleRepository.save(any(UserRole.class))).thenReturn(userRole);

        // When
        User createdUser = userService.createUser(user, "STUDENT");

        // Then
        assertThat(createdUser).isNotNull();
        assertThat(createdUser.getId()).isEqualTo(1L);
        assertThat(createdUser.getEmail()).isEqualTo("test@icesi.edu.co");
        assertThat(createdUser.getActive()).isTrue();

        verify(userRepository).existsByEmail(user.getEmail());
        verify(roleRepository).findByName("STUDENT");
        verify(userRepository).save(any(User.class));
        verify(userRoleRepository).save(any(UserRole.class));
    }

    @Test
    @DisplayName("Crear usuario con email duplicado - debe lanzar excepción")
    void createUser_WithDuplicateEmail_ThrowsException() {
        // Given
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> userService.createUser(user, "STUDENT"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("El email ya está registrado");

        verify(userRepository).existsByEmail(user.getEmail());
        verify(roleRepository, never()).findByName(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Crear usuario con rol inexistente - debe lanzar excepción")
    void createUser_WithNonExistentRole_ThrowsException() {
        // Given
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(false);
        when(roleRepository.findByName("INVALID_ROLE")).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> userService.createUser(user, "INVALID_ROLE"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Rol no encontrado: INVALID_ROLE");

        verify(userRepository).existsByEmail(user.getEmail());
        verify(roleRepository).findByName("INVALID_ROLE");
        verify(userRepository, never()).save(any(User.class));
    }

    // ============================================
    // PRUEBAS DE CONSULTA
    // ============================================

    @Test
    @DisplayName("Obtener usuario por ID existente")
    void getUserById_ExistingId_ReturnsUser() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // When
        Optional<User> foundUser = userService.getUserById(1L);

        // Then
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getId()).isEqualTo(1L);
        assertThat(foundUser.get().getEmail()).isEqualTo("test@icesi.edu.co");

        verify(userRepository).findById(1L);
    }

    @Test
    @DisplayName("Obtener usuario por ID inexistente - retorna vacío")
    void getUserById_NonExistingId_ReturnsEmpty() {
        // Given
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // When
        Optional<User> foundUser = userService.getUserById(99L);

        // Then
        assertThat(foundUser).isEmpty();

        verify(userRepository).findById(99L);
    }

    @Test
    @DisplayName("Obtener usuario por email existente")
    void getUserByEmail_ExistingEmail_ReturnsUser() {
        // Given
        when(userRepository.findByEmail("test@icesi.edu.co")).thenReturn(Optional.of(user));

        // When
        Optional<User> foundUser = userService.getUserByEmail("test@icesi.edu.co");

        // Then
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getEmail()).isEqualTo("test@icesi.edu.co");

        verify(userRepository).findByEmail("test@icesi.edu.co");
    }

    @Test
    @DisplayName("Obtener todos los usuarios")
    void getAllUsers_ReturnsList() {
        // Given
        User user2 = new User();
        user2.setId(2L);
        user2.setEmail("test2@icesi.edu.co");
        user2.setName("Test User 2");

        when(userRepository.findAll()).thenReturn(Arrays.asList(user, user2));

        // When
        List<User> users = userService.getAllUsers();

        // Then
        assertThat(users).hasSize(2);
        assertThat(users).extracting(User::getEmail)
                .containsExactly("test@icesi.edu.co", "test2@icesi.edu.co");

        verify(userRepository).findAll();
    }

    @Test
    @DisplayName("Verificar si usuario tiene rol específico")
    void hasRole_ReturnsTrue() {
        // Given
        when(userRepository.existsByUserRoles_User_IdAndUserRoles_Role_NameAndUserRoles_IsActiveTrue(1L, "STUDENT")).thenReturn(true);

        // When
        boolean hasRole = userService.hasRole(1L, "STUDENT");

        // Then
        assertThat(hasRole).isTrue();

        verify(userRepository).existsByUserRoles_User_IdAndUserRoles_Role_NameAndUserRoles_IsActiveTrue(1L, "STUDENT");
    }

    // ============================================
    // PRUEBAS DE ACTUALIZACIÓN
    // ============================================

    @Test
    @DisplayName("Actualizar usuario exitosamente")
    void updateUser_Success() {
        // Given
        User updatedDetails = new User();
        updatedDetails.setName("Updated Name");
        updatedDetails.setProfilePicture("new-pic.jpg");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        // When
        User updatedUser = userService.updateUser(1L, updatedDetails);

        // Then
        assertThat(updatedUser).isNotNull();
        assertThat(updatedUser.getName()).isEqualTo("Updated Name");
        assertThat(updatedUser.getProfilePicture()).isEqualTo("new-pic.jpg");

        verify(userRepository).findById(1L);
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("Actualizar usuario inexistente - lanza excepción")
    void updateUser_NonExistingUser_ThrowsException() {
        // Given
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> userService.updateUser(99L, new User()))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Usuario no encontrado");

        verify(userRepository).findById(99L);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Asignar rol a usuario - rol nuevo")
    void assignRoleToUser_NewRole_Success() {
        // Given
        Role newRole = new Role();
        newRole.setId(2L);
        newRole.setName("TRAINER");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(roleRepository.findById(2L)).thenReturn(Optional.of(newRole));
        when(userRoleRepository.findById(any(UserRole.UserRoleId.class))).thenReturn(Optional.empty());
        when(userRoleRepository.save(any(UserRole.class))).thenReturn(userRole);

        // When
        User result = userService.assignRoleToUser(1L, 2L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);

        verify(userRoleRepository).save(any(UserRole.class));
    }

    @Test
    @DisplayName("Asignar rol a usuario - rol existente inactivo - reactivar")
    void assignRoleToUser_ExistingInactiveRole_Reactivates() {
        // Given
        Role existingRole = new Role();
        existingRole.setId(1L);
        existingRole.setName("STUDENT");

        UserRole inactiveUserRole = new UserRole();
        inactiveUserRole.setId(new UserRole.UserRoleId(1L, 1L));
        inactiveUserRole.setIsActive(false);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(roleRepository.findById(1L)).thenReturn(Optional.of(existingRole));
        when(userRoleRepository.findById(any(UserRole.UserRoleId.class)))
                .thenReturn(Optional.of(inactiveUserRole));
        when(userRoleRepository.save(any(UserRole.class))).thenReturn(inactiveUserRole);

        // When
        User result = userService.assignRoleToUser(1L, 1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(inactiveUserRole.getIsActive()).isTrue();

        verify(userRoleRepository).save(inactiveUserRole);
    }

    // ============================================
    // PRUEBAS DE ELIMINACIÓN/DESACTIVACIÓN
    // ============================================

    @Test
    @DisplayName("Desactivar usuario exitosamente")
    void deactivateUser_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        // When
        userService.deactivateUser(1L);

        // Then
        assertThat(user.getActive()).isFalse();

        verify(userRepository).findById(1L);
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("Desactivar usuario inexistente - lanza excepción")
    void deactivateUser_NonExistingUser_ThrowsException() {
        // Given
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> userService.deactivateUser(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Usuario no encontrado");

        verify(userRepository).findById(99L);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Remover rol de usuario exitosamente")
    void removeRoleFromUser_Success() {
        // Given
        when(userRoleRepository.findById(any(UserRole.UserRoleId.class)))
                .thenReturn(Optional.of(userRole));
        when(userRoleRepository.save(any(UserRole.class))).thenReturn(userRole);

        // When
        userService.removeRoleFromUser(1L, 1L);

        // Then
        assertThat(userRole.getIsActive()).isFalse();

        verify(userRoleRepository).findById(any(UserRole.UserRoleId.class));
        verify(userRoleRepository).save(userRole);
    }

    @Test
    @DisplayName("Remover rol inexistente - lanza excepción")
    void removeRoleFromUser_NonExistingAssignment_ThrowsException() {
        // Given
        when(userRoleRepository.findById(any(UserRole.UserRoleId.class)))
                .thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> userService.removeRoleFromUser(99L, 99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Asignación no encontrada");

        verify(userRoleRepository).findById(any(UserRole.UserRoleId.class));
        verify(userRoleRepository, never()).save(any(UserRole.class));
    }
}