package com.icesi.activity.service;

import com.icesi.activity.model.*;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.security.CustomUserDetails;
import com.icesi.activity.security.CustomUserDetailsService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomUserDetailsService – Tests unitarios")
class CustomUserDetailsServiceTest {

    @Mock private UserRepository userRepository;
    @InjectMocks private CustomUserDetailsService service;

    private User activeUser;
    private User inactiveUser;

    @BeforeEach
    void setUp() {
        activeUser = new User();
        activeUser.setId(1L); activeUser.setEmail("activo@icesi.edu.co");
        activeUser.setName("Activo"); activeUser.setPasswordHash("$2a$hash");
        activeUser.setActive(true); activeUser.setRegistrationDate(LocalDateTime.now());
        activeUser.setUserRoles(new ArrayList<>());

        inactiveUser = new User();
        inactiveUser.setId(2L); inactiveUser.setEmail("inactivo@icesi.edu.co");
        inactiveUser.setName("Inactivo"); inactiveUser.setPasswordHash("$2a$hash");
        inactiveUser.setActive(false); inactiveUser.setRegistrationDate(LocalDateTime.now());
        inactiveUser.setUserRoles(new ArrayList<>());
    }

    @Test @DisplayName("✅ loadUserByUsername retorna CustomUserDetails para usuario activo")
    void loadUserByUsername_ActiveUser_ReturnsDetails() {
        when(userRepository.findByEmail("activo@icesi.edu.co"))
                .thenReturn(Optional.of(activeUser));

        var details = service.loadUserByUsername("activo@icesi.edu.co");

        assertThat(details).isNotNull();
        assertThat(details).isInstanceOf(CustomUserDetails.class);
        assertThat(details.getUsername()).isEqualTo("activo@icesi.edu.co");
        assertThat(details.isEnabled()).isTrue();
        verify(userRepository).findByEmail("activo@icesi.edu.co");
    }

    @Test @DisplayName("❌ loadUserByUsername con email inexistente lanza UsernameNotFoundException")
    void loadUserByUsername_NotFound_ThrowsException() {
        when(userRepository.findByEmail("noexiste@icesi.edu.co"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.loadUserByUsername("noexiste@icesi.edu.co"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining("noexiste@icesi.edu.co");
    }

    @Test @DisplayName("❌ loadUserByUsername con usuario inactivo lanza UsernameNotFoundException")
    void loadUserByUsername_InactiveUser_ThrowsException() {
        when(userRepository.findByEmail("inactivo@icesi.edu.co"))
                .thenReturn(Optional.of(inactiveUser));

        assertThatThrownBy(() -> service.loadUserByUsername("inactivo@icesi.edu.co"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining("desactivado");
    }

    @Test @DisplayName("✅ loadUserByUsername carga correctamente con roles y permisos")
    void loadUserByUsername_UserWithRolesAndPermissions_AuthoritiesPopulated() {
        Role role = new Role(); role.setId(1L); role.setName("ADMIN"); role.setActive(true);
        SystemPermission perm = new SystemPermission();
        perm.setId(1L); perm.setPermissionName("MANAGE_USERS");
        perm.setResourceName("USER"); perm.setActionName("MANAGE");
        perm.setRolePermissions(new ArrayList<>());
        RolePermission rp = new RolePermission();
        rp.setId(new RolePermission.RolePermissionId(1L, 1L));
        rp.setRole(role); rp.setPermission(perm);
        role.setRolePermissions(List.of(rp)); role.setUserRoles(new ArrayList<>());

        UserRole ur = new UserRole();
        ur.setId(new UserRole.UserRoleId(1L, 1L));
        ur.setUser(activeUser); ur.setRole(role);
        ur.setIsActive(true); ur.setAssignedDate(LocalDateTime.now());
        activeUser.setUserRoles(List.of(ur));

        when(userRepository.findByEmail("activo@icesi.edu.co"))
                .thenReturn(Optional.of(activeUser));

        var details = service.loadUserByUsername("activo@icesi.edu.co");

        assertThat(details.getAuthorities())
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))
                .anyMatch(a -> a.getAuthority().equals("MANAGE_USERS"));
    }
}