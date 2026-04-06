package com.icesi.activity.security;

import com.icesi.activity.model.User;
import com.icesi.activity.model.UserRole;
import com.icesi.activity.model.RolePermission;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class CustomUserDetails implements UserDetails {

    private final User user;

    public CustomUserDetails(User user) {
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Obtener roles activos del usuario
        List<String> roles = user.getUserRoles().stream()
                .filter(UserRole::getIsActive)
                .map(userRole -> userRole.getRole().getName())
                .collect(Collectors.toList());

        // Obtener permisos de los roles activos
        List<String> permissions = user.getUserRoles().stream()
                .filter(UserRole::getIsActive)
                .flatMap(userRole -> userRole.getRole().getRolePermissions().stream())
                .map(RolePermission::getPermission)
                .map(permission -> permission.getPermissionName())
                .collect(Collectors.toList());

        List<SimpleGrantedAuthority> authorities = new ArrayList<>();

        // Agregar roles como authorities (Spring Security automáticamente agrega ROLE_ prefix)
        authorities.addAll(roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList()));

        // Agregar permisos como authorities
        authorities.addAll(permissions.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList()));

        return authorities;
    }

    @Override
    public String getPassword() {
        return user.getPasswordHash();
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return user.getActive();
    }

    public User getUser() {
        return user;
    }

    public String getName() {
        return user.getName();
    }

    public Long getId() {
        return user.getId();
    }
}