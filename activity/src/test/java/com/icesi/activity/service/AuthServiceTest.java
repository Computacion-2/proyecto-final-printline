package com.icesi.activity.service;

import com.icesi.activity.dto.AuthResponse;
import com.icesi.activity.dto.LoginRequest;
import com.icesi.activity.dto.RegisterRequest;
import com.icesi.activity.model.Role;
import com.icesi.activity.model.User;
import com.icesi.activity.model.UserRole;
import com.icesi.activity.repository.RoleRepository;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.repository.UserRoleRepository;
import com.icesi.activity.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthServiceImpl – Tests unitarios")
class AuthServiceTest {

    @Mock private UserRepository     userRepository;
    @Mock private RoleRepository     roleRepository;
    @Mock private UserRoleRepository userRoleRepository;
    @Mock private PasswordEncoder    passwordEncoder;

    @InjectMocks
    private AuthServiceImpl authService;

    private User   activeUser;
    private User   inactiveUser;
    private Role   studentRole;

    @BeforeEach
    void setUp() {
        studentRole = new Role();
        studentRole.setId(1L);
        studentRole.setName("STUDENT");
        studentRole.setActive(true);

        UserRole userRole = new UserRole();
        userRole.setId(new UserRole.UserRoleId(1L, 1L));
        userRole.setRole(studentRole);
        userRole.setIsActive(true);

        activeUser = new User();
        activeUser.setId(1L);
        activeUser.setEmail("activo@icesi.edu.co");
        activeUser.setName("Usuario Activo");
        activeUser.setPasswordHash("$2a$hashed");
        activeUser.setActive(true);
        activeUser.setRegistrationDate(LocalDateTime.now());
        activeUser.setUserRoles(List.of(userRole));

        inactiveUser = new User();
        inactiveUser.setId(2L);
        inactiveUser.setEmail("inactivo@icesi.edu.co");
        inactiveUser.setName("Usuario Inactivo");
        inactiveUser.setPasswordHash("$2a$hashed");
        inactiveUser.setActive(false);
        inactiveUser.setRegistrationDate(LocalDateTime.now());
        inactiveUser.setUserRoles(new ArrayList<>());
    }

    // =========================================================================
    // LOGIN
    // =========================================================================
    @Nested
    @DisplayName("login()")
    class LoginTests {

        @Test
        @DisplayName("✅ Login exitoso con credenciales correctas")
        void login_Success() {
            LoginRequest req = new LoginRequest();
            req.setEmail("activo@icesi.edu.co");
            req.setPassword("password123");

            when(userRepository.findByEmail("activo@icesi.edu.co")).thenReturn(Optional.of(activeUser));
            when(passwordEncoder.matches("password123", "$2a$hashed")).thenReturn(true);
            when(userRepository.save(any(User.class))).thenReturn(activeUser);

            AuthResponse res = authService.login(req);

            assertThat(res).isNotNull();
            assertThat(res.getEmail()).isEqualTo("activo@icesi.edu.co");
            assertThat(res.getName()).isEqualTo("Usuario Activo");
            assertThat(res.getRole()).isEqualTo("STUDENT");
            assertThat(res.getMessage()).contains("exitoso");

            verify(userRepository).findByEmail("activo@icesi.edu.co");
            verify(passwordEncoder).matches("password123", "$2a$hashed");
            verify(userRepository).save(activeUser); // lastAccess actualizado
        }

        @Test
        @DisplayName("❌ Login con email inexistente lanza RuntimeException")
        void login_UserNotFound_ThrowsException() {
            LoginRequest req = new LoginRequest();
            req.setEmail("noexiste@icesi.edu.co");
            req.setPassword("password");

            when(userRepository.findByEmail("noexiste@icesi.edu.co")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> authService.login(req))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Usuario no encontrado");

            verify(userRepository).findByEmail("noexiste@icesi.edu.co");
            verifyNoInteractions(passwordEncoder);
        }

        @Test
        @DisplayName("❌ Login con usuario inactivo lanza RuntimeException")
        void login_InactiveUser_ThrowsException() {
            LoginRequest req = new LoginRequest();
            req.setEmail("inactivo@icesi.edu.co");
            req.setPassword("password");

            when(userRepository.findByEmail("inactivo@icesi.edu.co")).thenReturn(Optional.of(inactiveUser));

            assertThatThrownBy(() -> authService.login(req))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("desactivado");

            verifyNoInteractions(passwordEncoder);
        }

        @Test
        @DisplayName("❌ Login con contraseña incorrecta lanza RuntimeException")
        void login_WrongPassword_ThrowsException() {
            LoginRequest req = new LoginRequest();
            req.setEmail("activo@icesi.edu.co");
            req.setPassword("incorrecta");

            when(userRepository.findByEmail("activo@icesi.edu.co")).thenReturn(Optional.of(activeUser));
            when(passwordEncoder.matches("incorrecta", "$2a$hashed")).thenReturn(false);

            assertThatThrownBy(() -> authService.login(req))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Contraseña incorrecta");

            verify(passwordEncoder).matches("incorrecta", "$2a$hashed");
            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("✅ Login actualiza el campo lastAccess del usuario")
        void login_UpdatesLastAccess() {
            LoginRequest req = new LoginRequest();
            req.setEmail("activo@icesi.edu.co");
            req.setPassword("password123");
            when(userRepository.findByEmail("activo@icesi.edu.co")).thenReturn(Optional.of(activeUser));
            when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            authService.login(req);

            assertThat(activeUser.getLastAccess()).isNotNull();
            verify(userRepository).save(activeUser);
        }

        @Test
        @DisplayName("✅ Login de usuario sin roles asigna rol por defecto STUDENT")
        void login_UserWithoutRoles_DefaultsToStudent() {
            activeUser.setUserRoles(new ArrayList<>()); // sin roles
            LoginRequest req = new LoginRequest();
            req.setEmail("activo@icesi.edu.co");
            req.setPassword("password123");
            when(userRepository.findByEmail("activo@icesi.edu.co")).thenReturn(Optional.of(activeUser));
            when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
            when(userRepository.save(any(User.class))).thenReturn(activeUser);

            AuthResponse res = authService.login(req);

            assertThat(res.getRole()).isEqualTo("STUDENT");
        }
    }

    // =========================================================================
    // REGISTER
    // =========================================================================
    @Nested
    @DisplayName("register()")
    class RegisterTests {

        private RegisterRequest buildRequest(String email, String name, String pass, String role) {
            RegisterRequest r = new RegisterRequest();
            r.setEmail(email);
            r.setName(name);
            r.setPassword(pass);
            r.setRoleName(role);
            return r;
        }

        @Test
        @DisplayName("✅ Registro exitoso de nuevo usuario con rol STUDENT")
        void register_Success() {
            RegisterRequest req = buildRequest("nuevo@icesi.edu.co", "Nuevo Usuario", "pass123", "STUDENT");

            when(userRepository.existsByEmail("nuevo@icesi.edu.co")).thenReturn(false);
            when(passwordEncoder.encode("pass123")).thenReturn("$2a$encoded");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> {
                User u = inv.getArgument(0);
                u.setId(99L);
                return u;
            });
            when(roleRepository.findByName("STUDENT")).thenReturn(Optional.of(studentRole));
            when(userRoleRepository.save(any(UserRole.class))).thenReturn(new UserRole());

            AuthResponse res = authService.register(req);

            assertThat(res).isNotNull();
            assertThat(res.getEmail()).isEqualTo("nuevo@icesi.edu.co");
            assertThat(res.getName()).isEqualTo("Nuevo Usuario");
            assertThat(res.getRole()).isEqualTo("STUDENT");
            assertThat(res.getMessage()).contains("Registro exitoso");

            verify(userRepository).existsByEmail("nuevo@icesi.edu.co");
            verify(passwordEncoder).encode("pass123");
            verify(userRepository).save(any(User.class));
            verify(userRoleRepository).save(any(UserRole.class));
        }

        @Test
        @DisplayName("❌ Registro con email duplicado lanza RuntimeException")
        void register_DuplicateEmail_ThrowsException() {
            RegisterRequest req = buildRequest("activo@icesi.edu.co", "Otro", "pass", "STUDENT");
            when(userRepository.existsByEmail("activo@icesi.edu.co")).thenReturn(true);

            assertThatThrownBy(() -> authService.register(req))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("El email ya está registrado");

            verify(userRepository).existsByEmail("activo@icesi.edu.co");
            verify(userRepository, never()).save(any());
            verify(passwordEncoder, never()).encode(anyString());
        }

        @Test
        @DisplayName("✅ Registro con rol inexistente igual crea al usuario (sin asignar rol)")
        void register_RoleNotFound_CreatesUserWithoutRole() {
            RegisterRequest req = buildRequest("nuevo2@icesi.edu.co", "Nuevo2", "pass", "NONEXISTENT");

            when(userRepository.existsByEmail("nuevo2@icesi.edu.co")).thenReturn(false);
            when(passwordEncoder.encode("pass")).thenReturn("$2a$encoded");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> {
                User u = inv.getArgument(0); u.setId(100L); return u;
            });
            when(roleRepository.findByName("NONEXISTENT")).thenReturn(Optional.empty());

            AuthResponse res = authService.register(req);

            assertThat(res).isNotNull();
            assertThat(res.getEmail()).isEqualTo("nuevo2@icesi.edu.co");
            // El UserRole NO se persiste porque el rol no existe
            verify(userRoleRepository, never()).save(any());
        }

        @Test
        @DisplayName("✅ Registro encripta la contraseña antes de guardar")
        void register_PasswordIsHashed() {
            RegisterRequest req = buildRequest("hash@icesi.edu.co", "Hash", "plaintext", "STUDENT");

            when(userRepository.existsByEmail(anyString())).thenReturn(false);
            when(passwordEncoder.encode("plaintext")).thenReturn("$2a$HASHED");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> {
                User u = inv.getArgument(0); u.setId(50L); return u;
            });
            when(roleRepository.findByName("STUDENT")).thenReturn(Optional.of(studentRole));
            when(userRoleRepository.save(any())).thenReturn(new UserRole());

            authService.register(req);

            verify(passwordEncoder).encode("plaintext");
            verify(userRepository).save(argThat(u -> "$2a$HASHED".equals(u.getPasswordHash())));
        }

        @Test
        @DisplayName("✅ Registro establece active=true y registrationDate en el usuario")
        void register_SetsActiveAndRegistrationDate() {
            RegisterRequest req = buildRequest("dates@icesi.edu.co", "Dates", "pass", "STUDENT");

            when(userRepository.existsByEmail(anyString())).thenReturn(false);
            when(passwordEncoder.encode(anyString())).thenReturn("$2a$hash");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> {
                User u = inv.getArgument(0); u.setId(77L); return u;
            });
            when(roleRepository.findByName("STUDENT")).thenReturn(Optional.of(studentRole));
            when(userRoleRepository.save(any())).thenReturn(new UserRole());

            authService.register(req);

            verify(userRepository).save(argThat(u ->
                    Boolean.TRUE.equals(u.getActive()) && u.getRegistrationDate() != null
            ));
        }
    }

    // =========================================================================
    // LOGOUT
    // =========================================================================
    @Nested
    @DisplayName("logout()")
    class LogoutTests {

        @Test
        @DisplayName("✅ logout() no lanza excepción para email válido")
        void logout_DoesNotThrow() {
            org.junit.jupiter.api.Assertions.assertDoesNotThrow(
                    () -> authService.logout("activo@icesi.edu.co")
            );
        }

        @Test
        @DisplayName("✅ logout() no interactúa con repositorios")
        void logout_NoRepositoryInteraction() {
            authService.logout("cualquier@icesi.edu.co");
            verifyNoInteractions(userRepository, roleRepository, userRoleRepository, passwordEncoder);
        }
    }

    // =========================================================================
    // IS AUTHENTICATED
    // =========================================================================
    @Nested
    @DisplayName("isAuthenticated()")
    class IsAuthenticatedTests {

        @Test
        @DisplayName("✅ Retorna true para usuario activo existente")
        void isAuthenticated_ActiveUser_ReturnsTrue() {
            when(userRepository.findByEmail("activo@icesi.edu.co")).thenReturn(Optional.of(activeUser));

            boolean result = authService.isAuthenticated("activo@icesi.edu.co");

            assertThat(result).isTrue();
            verify(userRepository).findByEmail("activo@icesi.edu.co");
        }

        @Test
        @DisplayName("❌ Retorna false para usuario inactivo")
        void isAuthenticated_InactiveUser_ReturnsFalse() {
            when(userRepository.findByEmail("inactivo@icesi.edu.co")).thenReturn(Optional.of(inactiveUser));

            boolean result = authService.isAuthenticated("inactivo@icesi.edu.co");

            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("❌ Retorna false cuando el email no existe")
        void isAuthenticated_UserNotFound_ReturnsFalse() {
            when(userRepository.findByEmail("noexiste@icesi.edu.co")).thenReturn(Optional.empty());

            boolean result = authService.isAuthenticated("noexiste@icesi.edu.co");

            assertThat(result).isFalse();
        }
    }
}