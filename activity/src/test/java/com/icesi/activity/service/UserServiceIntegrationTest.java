package com.icesi.activity.service;

import com.icesi.activity.model.Role;
import com.icesi.activity.model.User;
import com.icesi.activity.repository.RoleRepository;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserServiceIntegrationTest {
    // Obviar Test de Integracion :)

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserServiceImpl userService;

    private Role role;

    @BeforeEach
    void setUp() {
        // Crear rol de prueba en BD real
        role = new Role();
        role.setName("STUDENT_INTEGRATION");
        role.setDescription("Rol para pruebas de integración");
        role.setActive(true);
        role = roleRepository.save(role);
    }

    @Test
    @DisplayName("Integración: Crear usuario con rol - flujo completo")
    void createUser_Integration_Success() {
        // Given
        User user = new User();
        user.setEmail("integration@icesi.edu.co");
        user.setName("Integration Test");
        user.setPasswordHash("password123");

        // When
        User createdUser = userService.createUser(user, "STUDENT_INTEGRATION");

        // Then
        assertThat(createdUser.getId()).isNotNull();
        assertThat(createdUser.getEmail()).isEqualTo("integration@icesi.edu.co");
        assertThat(createdUser.getActive()).isTrue();

        // Verificar en BD
        User foundUser = userRepository.findById(createdUser.getId()).orElse(null);
        assertThat(foundUser).isNotNull();
        assertThat(foundUser.getEmail()).isEqualTo("integration@icesi.edu.co");

        // Verificar rol asignado
        boolean hasRole = userService.hasRole(createdUser.getId(), "STUDENT_INTEGRATION");
        assertThat(hasRole).isTrue();
    }

    @Test
    @DisplayName("Integración: Crear usuario con email duplicado - falla")
    void createUser_Integration_DuplicateEmail_ThrowsException() {
        // Given
        User user1 = new User();
        user1.setEmail("duplicate@icesi.edu.co");
        user1.setName("User 1");
        user1.setPasswordHash("pass");
        userService.createUser(user1, "STUDENT_INTEGRATION");

        User user2 = new User();
        user2.setEmail("duplicate@icesi.edu.co");
        user2.setName("User 2");
        user2.setPasswordHash("pass");

        // When/Then
        assertThatThrownBy(() -> userService.createUser(user2, "STUDENT_INTEGRATION"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("El email ya está registrado");
    }

    @Test
    @DisplayName("Integración: Actualizar usuario - funciona")
    void updateUser_Integration_Success() {
        // Given
        User user = new User();
        user.setEmail("update@icesi.edu.co");
        user.setName("Original Name");
        user.setPasswordHash("pass");
        user = userService.createUser(user, "STUDENT_INTEGRATION");

        User updatedDetails = new User();
        updatedDetails.setName("Updated Name");

        // When
        User updatedUser = userService.updateUser(user.getId(), updatedDetails);

        // Then
        assertThat(updatedUser.getName()).isEqualTo("Updated Name");

        // Verificar persistencia
        User foundUser = userRepository.findById(user.getId()).orElse(null);
        assertThat(foundUser).isNotNull();
        assertThat(foundUser.getName()).isEqualTo("Updated Name");
    }

    @Test
    @DisplayName("Integración: Desactivar usuario - funciona")
    void deactivateUser_Integration_Success() {
        // Given
        User user = new User();
        user.setEmail("deactivate@icesi.edu.co");
        user.setName("To Deactivate");
        user.setPasswordHash("pass");
        user = userService.createUser(user, "STUDENT_INTEGRATION");

        // When
        userService.deactivateUser(user.getId());

        // Then
        User foundUser = userRepository.findById(user.getId()).orElse(null);
        assertThat(foundUser).isNotNull();
        assertThat(foundUser.getActive()).isFalse();
    }
}