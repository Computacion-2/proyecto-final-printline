package com.icesi.activity.service;

import com.icesi.activity.model.*;
import com.icesi.activity.security.CustomUserDetails;
import org.junit.jupiter.api.*;
import org.springframework.security.core.GrantedAuthority;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;

@DisplayName("CustomUserDetails – Tests unitarios")
class CustomUserDetailsTest {

    // ── helpers ──────────────────────────────────────────────────────────────
    private User buildUser(boolean active) {
        User u = new User();
        u.setId(1L); u.setName("Test User");
        u.setEmail("test@icesi.edu.co");
        u.setPasswordHash("$2a$hashedPassword");
        u.setActive(active);
        u.setRegistrationDate(LocalDateTime.now());
        u.setUserRoles(new ArrayList<>());
        return u;
    }

    private Role buildRole(String name) {
        Role r = new Role(); r.setId(1L); r.setName(name); r.setActive(true);
        r.setRolePermissions(new ArrayList<>()); r.setUserRoles(new ArrayList<>());
        return r;
    }

    private SystemPermission buildPermission(String name) {
        SystemPermission p = new SystemPermission();
        p.setId(1L); p.setPermissionName(name);
        p.setResourceName("RESOURCE"); p.setActionName("READ");
        p.setRolePermissions(new ArrayList<>());
        return p;
    }

    private UserRole buildUserRole(User user, Role role, boolean active) {
        UserRole ur = new UserRole();
        ur.setId(new UserRole.UserRoleId(user.getId(), role.getId()));
        ur.setUser(user); ur.setRole(role);
        ur.setIsActive(active); ur.setAssignedDate(LocalDateTime.now());
        return ur;
    }

    private RolePermission buildRolePermission(Role role, SystemPermission perm) {
        RolePermission rp = new RolePermission();
        rp.setId(new RolePermission.RolePermissionId(role.getId(), perm.getId()));
        rp.setRole(role); rp.setPermission(perm);
        return rp;
    }

    // ── getAuthorities ────────────────────────────────────────────────────────
    @Nested @DisplayName("getAuthorities()")
    class AuthoritiesTests {

        @Test @DisplayName("✅ Usuario sin roles retorna authorities vacías")
        void getAuthorities_NoRoles_Empty() {
            User user = buildUser(true);
            CustomUserDetails details = new CustomUserDetails(user);

            Collection<? extends GrantedAuthority> auths = details.getAuthorities();

            assertThat(auths).isEmpty();
        }

        @Test @DisplayName("✅ Rol activo se agrega como ROLE_<NAME>")
        void getAuthorities_ActiveRole_AddedWithPrefix() {
            User user = buildUser(true);
            Role role = buildRole("STUDENT");
            UserRole ur = buildUserRole(user, role, true);
            user.setUserRoles(List.of(ur));

            CustomUserDetails details = new CustomUserDetails(user);
            Collection<? extends GrantedAuthority> auths = details.getAuthorities();

            assertThat(auths).anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT"));
        }

        @Test @DisplayName("✅ Rol inactivo NO se agrega a authorities")
        void getAuthorities_InactiveRole_NotIncluded() {
            User user = buildUser(true);
            Role role = buildRole("TRAINER");
            UserRole ur = buildUserRole(user, role, false); // inactive
            user.setUserRoles(List.of(ur));

            CustomUserDetails details = new CustomUserDetails(user);
            Collection<? extends GrantedAuthority> auths = details.getAuthorities();

            assertThat(auths).noneMatch(a -> a.getAuthority().contains("TRAINER"));
        }

        @Test @DisplayName("✅ Permisos del rol activo se agregan sin prefijo")
        void getAuthorities_ActiveRoleWithPermissions_PermissionsIncluded() {
            User user = buildUser(true);
            Role role = buildRole("ADMIN");
            SystemPermission perm = buildPermission("MANAGE_USERS");
            RolePermission rp = buildRolePermission(role, perm);
            role.setRolePermissions(List.of(rp));
            UserRole ur = buildUserRole(user, role, true);
            user.setUserRoles(List.of(ur));

            CustomUserDetails details = new CustomUserDetails(user);
            Collection<? extends GrantedAuthority> auths = details.getAuthorities();

            assertThat(auths).anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            assertThat(auths).anyMatch(a -> a.getAuthority().equals("MANAGE_USERS"));
        }

        @Test @DisplayName("✅ Múltiples roles y permisos se acumulan todos")
        void getAuthorities_MultipleRolesAndPermissions_AllIncluded() {
            User user = buildUser(true);

            Role role1 = buildRole("STUDENT");
            SystemPermission perm1 = buildPermission("VIEW_ROUTINES");
            RolePermission rp1 = buildRolePermission(role1, perm1);
            role1.setRolePermissions(List.of(rp1));

            Role role2 = buildRole("TRAINER");
            role2.setId(2L);
            SystemPermission perm2 = buildPermission("CREATE_EXERCISE");
            perm2.setId(2L);
            RolePermission rp2 = buildRolePermission(role2, perm2);
            role2.setRolePermissions(List.of(rp2));

            UserRole ur1 = buildUserRole(user, role1, true);
            UserRole ur2 = new UserRole();
            ur2.setId(new UserRole.UserRoleId(1L, 2L));
            ur2.setUser(user); ur2.setRole(role2); ur2.setIsActive(true);
            ur2.setAssignedDate(LocalDateTime.now());

            user.setUserRoles(List.of(ur1, ur2));

            CustomUserDetails details = new CustomUserDetails(user);
            Collection<? extends GrantedAuthority> auths = details.getAuthorities();

            List<String> authorityNames = auths.stream()
                    .map(GrantedAuthority::getAuthority).toList();

            assertThat(authorityNames).contains("ROLE_STUDENT", "ROLE_TRAINER",
                    "VIEW_ROUTINES", "CREATE_EXERCISE");
            assertThat(auths).hasSize(4);
        }

        @Test @DisplayName("✅ Rol activo con permisos vacíos solo agrega el rol")
        void getAuthorities_ActiveRoleNoPermissions_OnlyRoleAdded() {
            User user = buildUser(true);
            Role role = buildRole("EMPLOYEE");
            // no permissions
            UserRole ur = buildUserRole(user, role, true);
            user.setUserRoles(List.of(ur));

            CustomUserDetails details = new CustomUserDetails(user);
            Collection<? extends GrantedAuthority> auths = details.getAuthorities();

            assertThat(auths).hasSize(1);
            assertThat(auths.iterator().next().getAuthority()).isEqualTo("ROLE_EMPLOYEE");
        }
    }

    @Nested @DisplayName("UserDetails interface methods")
    class UserDetailsMethods {

        private CustomUserDetails details;
        private User user;

        @BeforeEach
        void setup() {
            user = buildUser(true);
            details = new CustomUserDetails(user);
        }

        @Test @DisplayName("✅ getPassword retorna el hash almacenado")
        void getPassword_ReturnsHash() {
            assertThat(details.getPassword()).isEqualTo("$2a$hashedPassword");
        }

        @Test @DisplayName("✅ getUsername retorna el email del usuario")
        void getUsername_ReturnsEmail() {
            assertThat(details.getUsername()).isEqualTo("test@icesi.edu.co");
        }

        @Test @DisplayName("✅ isEnabled retorna true cuando active=true")
        void isEnabled_ActiveUser_ReturnsTrue() {
            assertThat(details.isEnabled()).isTrue();
        }

        @Test @DisplayName("✅ isEnabled retorna false cuando active=false")
        void isEnabled_InactiveUser_ReturnsFalse() {
            User inactive = buildUser(false);
            CustomUserDetails inactiveDetails = new CustomUserDetails(inactive);
            assertThat(inactiveDetails.isEnabled()).isFalse();
        }

        @Test @DisplayName("✅ isAccountNonExpired siempre retorna true")
        void isAccountNonExpired_AlwaysTrue() {
            assertThat(details.isAccountNonExpired()).isTrue();
        }

        @Test @DisplayName("✅ isAccountNonLocked siempre retorna true")
        void isAccountNonLocked_AlwaysTrue() {
            assertThat(details.isAccountNonLocked()).isTrue();
        }

        @Test @DisplayName("✅ isCredentialsNonExpired siempre retorna true")
        void isCredentialsNonExpired_AlwaysTrue() {
            assertThat(details.isCredentialsNonExpired()).isTrue();
        }
    }

    @Nested @DisplayName("Custom convenience methods")
    class CustomMethods {

        @Test @DisplayName("✅ getUser retorna el objeto User subyacente")
        void getUser_ReturnsUser() {
            User user = buildUser(true);
            CustomUserDetails details = new CustomUserDetails(user);
            assertThat(details.getUser()).isSameAs(user);
        }

        @Test @DisplayName("✅ getName retorna el nombre del usuario")
        void getName_ReturnsName() {
            User user = buildUser(true);
            CustomUserDetails details = new CustomUserDetails(user);
            assertThat(details.getName()).isEqualTo("Test User");
        }

        @Test @DisplayName("✅ getId retorna el ID del usuario")
        void getId_ReturnsId() {
            User user = buildUser(true);
            CustomUserDetails details = new CustomUserDetails(user);
            assertThat(details.getId()).isEqualTo(1L);
        }
    }
}