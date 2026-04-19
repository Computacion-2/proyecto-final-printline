package com.icesi.activity.service;

import com.icesi.activity.model.Role;
import com.icesi.activity.model.User;
import com.icesi.activity.model.UserRole;
import com.icesi.activity.repository.RoleRepository;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.repository.UserRoleRepository;
import com.icesi.activity.service.impl.UserServiceImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * UserServiceCoverageTest
 * Targets specifically the branches NOT covered by the existing UserServiceTest:
 *  - updateUserPassword (not tested at all)
 *  - getUsersByRole (stream filter branch)
 *  - getActiveUsers (stream filter branch)
 *  - deleteUserPermanently
 *  - getUserRoles
 *  - assignRoleToUser → reactivate existing-inactive branch
 *  - getUserByEmail
 *  - getAllUsers empty result
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserServiceImpl – Coverage gap tests")
class UserServiceCoverageTest {

    @Mock private UserRepository     userRepository;
    @Mock private RoleRepository     roleRepository;
    @Mock private UserRoleRepository userRoleRepository;
    @Mock private PasswordEncoder    passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    // ── fixtures ──────────────────────────────────────────────────────────────
    private User   activeUser;
    private User   inactiveUser;
    private Role   studentRole;
    private Role   trainerRole;

    @BeforeEach
    void setUp() {
        studentRole = new Role(); studentRole.setId(1L); studentRole.setName("STUDENT"); studentRole.setActive(true);
        trainerRole = new Role(); trainerRole.setId(2L); trainerRole.setName("TRAINER"); trainerRole.setActive(true);

        UserRole activeUR = new UserRole();
        activeUR.setId(new UserRole.UserRoleId(1L, 1L));
        activeUR.setRole(studentRole); activeUR.setIsActive(true);
        activeUR.setAssignedDate(LocalDateTime.now());

        activeUser = new User(); activeUser.setId(1L);
        activeUser.setEmail("activo@icesi.edu.co"); activeUser.setName("Activo");
        activeUser.setPasswordHash("$old"); activeUser.setActive(true);
        activeUser.setRegistrationDate(LocalDateTime.now());
        activeUser.setUserRoles(List.of(activeUR));
        activeUR.setUser(activeUser);

        inactiveUser = new User(); inactiveUser.setId(2L);
        inactiveUser.setEmail("inactivo@icesi.edu.co"); inactiveUser.setName("Inactivo");
        inactiveUser.setPasswordHash("$old"); inactiveUser.setActive(false);
        inactiveUser.setRegistrationDate(LocalDateTime.now());
        inactiveUser.setUserRoles(new ArrayList<>());
    }

    // updateUserPassword
    @Nested @DisplayName("updateUserPassword()")
    class UpdatePasswordTests {

        @Test @DisplayName("✅ Actualiza contraseña con hash BCrypt")
        void updatePassword_Success() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(activeUser));
            when(passwordEncoder.encode("nuevaPass123")).thenReturn("$2a$newHash");
            when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            User result = userService.updateUserPassword(1L, "nuevaPass123");

            assertThat(result.getPasswordHash()).isEqualTo("$2a$newHash");
            verify(passwordEncoder).encode("nuevaPass123");
            verify(userRepository).save(activeUser);
        }

        @Test @DisplayName("❌ Usuario inexistente lanza RuntimeException")
        void updatePassword_UserNotFound() {
            when(userRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.updateUserPassword(99L, "pass"))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Usuario no encontrado");

            verifyNoInteractions(passwordEncoder);
        }
    }

    // getUsersByRole — stream filter branch
    @Nested @DisplayName("getUsersByRole()")
    class GetUsersByRoleTests {

        @Test @DisplayName("✅ Retorna solo usuarios con el rol activo indicado")
        void getUsersByRole_FiltersCorrectly() {
            // activeUser has STUDENT, inactiveUser has none
            when(userRepository.findAll()).thenReturn(List.of(activeUser, inactiveUser));

            List<User> result = userService.getUsersByRole("STUDENT");

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getId()).isEqualTo(1L);
        }

        @Test @DisplayName("✅ Rol inactivo en un usuario no lo incluye en el resultado")
        void getUsersByRole_InactiveRoleNotCounted() {
            UserRole inactiveUR = new UserRole();
            inactiveUR.setId(new UserRole.UserRoleId(1L, 1L));
            inactiveUR.setRole(studentRole); inactiveUR.setIsActive(false);
            inactiveUR.setUser(activeUser); inactiveUR.setAssignedDate(LocalDateTime.now());
            activeUser.setUserRoles(List.of(inactiveUR));

            when(userRepository.findAll()).thenReturn(List.of(activeUser));

            List<User> result = userService.getUsersByRole("STUDENT");

            assertThat(result).isEmpty();
        }

        @Test @DisplayName("✅ Retorna lista vacía si ningún usuario tiene el rol")
        void getUsersByRole_NoneMatch_Empty() {
            when(userRepository.findAll()).thenReturn(List.of(inactiveUser));

            List<User> result = userService.getUsersByRole("ADMIN");

            assertThat(result).isEmpty();
        }
    }

    // getActiveUsers — stream filter branch
    @Nested @DisplayName("getActiveUsers()")
    class GetActiveUsersTests {

        @Test @DisplayName("✅ Retorna solo usuarios con active=true")
        void getActiveUsers_FiltersInactive() {
            when(userRepository.findAll()).thenReturn(List.of(activeUser, inactiveUser));

            List<User> result = userService.getActiveUsers();

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getActive()).isTrue();
        }

        @Test @DisplayName("✅ Retorna vacío si todos los usuarios están inactivos")
        void getActiveUsers_AllInactive_Empty() {
            when(userRepository.findAll()).thenReturn(List.of(inactiveUser));

            List<User> result = userService.getActiveUsers();

            assertThat(result).isEmpty();
        }

        @Test @DisplayName("✅ Retorna todos si todos están activos")
        void getActiveUsers_AllActive_AllReturned() {
            when(userRepository.findAll()).thenReturn(List.of(activeUser));

            List<User> result = userService.getActiveUsers();

            assertThat(result).hasSize(1);
        }
    }

    // deleteUserPermanently
    @Nested @DisplayName("deleteUserPermanently()")
    class DeletePermanentlyTests {

        @Test @DisplayName("✅ Llama deleteById en el repositorio")
        void delete_CallsDeleteById() {
            doNothing().when(userRepository).deleteById(1L);

            userService.deleteUserPermanently(1L);

            verify(userRepository).deleteById(1L);
        }
    }

    // getUserRoles — not covered before
    @Nested @DisplayName("getUserRoles()")
    class GetUserRolesTests {

        @Test @DisplayName("✅ Retorna nombres de roles activos del usuario")
        void getUserRoles_ReturnsNames() {
            UserRole ur = new UserRole();
            ur.setId(new UserRole.UserRoleId(1L, 1L));
            ur.setRole(studentRole); ur.setIsActive(true);
            ur.setAssignedDate(LocalDateTime.now());

            when(userRoleRepository.findByUserIdAndIsActiveTrue(1L))
                    .thenReturn(List.of(ur));

            List<String> result = userService.getUserRoles(1L);

            assertThat(result).containsExactly("STUDENT");
        }

        @Test @DisplayName("✅ Retorna lista vacía si usuario no tiene roles activos")
        void getUserRoles_NoActiveRoles_EmptyList() {
            when(userRoleRepository.findByUserIdAndIsActiveTrue(1L))
                    .thenReturn(List.of());

            List<String> result = userService.getUserRoles(1L);

            assertThat(result).isEmpty();
        }

        @Test @DisplayName("✅ Retorna múltiples roles si los tiene")
        void getUserRoles_MultipleRoles() {
            UserRole ur1 = new UserRole(); ur1.setRole(studentRole); ur1.setIsActive(true);
            ur1.setId(new UserRole.UserRoleId(1L, 1L)); ur1.setAssignedDate(LocalDateTime.now());

            UserRole ur2 = new UserRole(); ur2.setRole(trainerRole); ur2.setIsActive(true);
            ur2.setId(new UserRole.UserRoleId(1L, 2L)); ur2.setAssignedDate(LocalDateTime.now());

            when(userRoleRepository.findByUserIdAndIsActiveTrue(1L))
                    .thenReturn(List.of(ur1, ur2));

            List<String> result = userService.getUserRoles(1L);

            assertThat(result).containsExactlyInAnyOrder("STUDENT", "TRAINER");
        }
    }

    // assignRoleToUser — reactivate existing-inactive branch (not covered)
    @Nested @DisplayName("assignRoleToUser() – reactivate branch")
    class AssignRoleReactivateBranch {

        @Test @DisplayName("✅ Reactiva un rol inactivo existente sin crear uno nuevo")
        void assignRole_ReactivatesInactiveExisting() {
            UserRole inactiveUR = new UserRole();
            inactiveUR.setId(new UserRole.UserRoleId(1L, 1L));
            inactiveUR.setUser(activeUser); inactiveUR.setRole(studentRole);
            inactiveUR.setIsActive(false); // inactive
            inactiveUR.setAssignedDate(LocalDateTime.now().minusDays(30));

            when(userRepository.findById(1L)).thenReturn(Optional.of(activeUser));
            when(roleRepository.findById(1L)).thenReturn(Optional.of(studentRole));
            when(userRoleRepository.findById(any(UserRole.UserRoleId.class)))
                    .thenReturn(Optional.of(inactiveUR));
            when(userRoleRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            User result = userService.assignRoleToUser(1L, 1L);

            assertThat(result).isNotNull();
            assertThat(inactiveUR.getIsActive()).isTrue();
            assertThat(inactiveUR.getAssignedDate()).isNotNull();
            // save called on reactivation, never a new UserRole created
            verify(userRoleRepository).save(inactiveUR);
        }
    }

    // getUserByEmail
    @Nested @DisplayName("getUserByEmail()")
    class GetByEmailTests {

        @Test @DisplayName("✅ Retorna usuario cuando existe")
        void getUserByEmail_Found() {
            when(userRepository.findByEmail("activo@icesi.edu.co"))
                    .thenReturn(Optional.of(activeUser));

            Optional<User> result = userService.getUserByEmail("activo@icesi.edu.co");

            assertThat(result).isPresent();
            assertThat(result.get().getEmail()).isEqualTo("activo@icesi.edu.co");
        }

        @Test @DisplayName("❌ Retorna vacío cuando no existe")
        void getUserByEmail_NotFound() {
            when(userRepository.findByEmail("no@icesi.edu.co")).thenReturn(Optional.empty());

            assertThat(userService.getUserByEmail("no@icesi.edu.co")).isEmpty();
        }
    }

    // getAllUsers
    @Test @DisplayName("✅ getAllUsers retorna lista de todos los usuarios")
    void getAllUsers_ReturnsList() {
        when(userRepository.findAll()).thenReturn(List.of(activeUser, inactiveUser));

        List<User> result = userService.getAllUsers();

        assertThat(result).hasSize(2);
        verify(userRepository).findAll();
    }

    @Test @DisplayName("✅ getAllUsers retorna vacío si no hay usuarios")
    void getAllUsers_Empty() {
        when(userRepository.findAll()).thenReturn(List.of());

        assertThat(userService.getAllUsers()).isEmpty();
    }
}
