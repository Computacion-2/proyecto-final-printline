package com.icesi.activity.service.impl;

import com.icesi.activity.dto.LoginRequest;
import com.icesi.activity.dto.RegisterRequest;
import com.icesi.activity.dto.AuthResponse;
import com.icesi.activity.model.User;
import com.icesi.activity.model.UserRole;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.repository.RoleRepository;
import com.icesi.activity.repository.UserRoleRepository;
import com.icesi.activity.service.IAuthService;
import com.icesi.activity.service.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public AuthResponse login(LoginRequest loginRequest) {
        Optional<User> userOpt = userRepository.findByEmail(loginRequest.getEmail());

        if (userOpt.isEmpty()) {
            throw new RuntimeException("Usuario no encontrado");
        }

        User user = userOpt.get();

        if (!user.getActive()) {
            throw new RuntimeException("Usuario desactivado. Contacta al administrador.");
        }

        // Verificar contrase (en prod, usar passwordEncoder.matches)
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Contraseña incorrecta");
        }

        // Actualizar ultimo acceso
        user.setLastAccess(LocalDateTime.now());
        userRepository.save(user);

        // Obtener rol activo del usuario
        String roleName = user.getUserRoles().stream()
                .filter(UserRole::getIsActive)
                .findFirst()
                .map(ur -> ur.getRole().getName())
                .orElse("STUDENT");

        return new AuthResponse(
                user.getEmail(),
                user.getName(),
                roleName,
                "Inicio de sesión exitoso"
        );
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest registerRequest) {
        // Verificar si el email ya existe
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        // Validar que las contraseñas coincidan
        /*
        if (!registerRequest.getPassword().equals(registerRequest.getConfirmPassword())) {
            throw new RuntimeException("Las contraseñas no coinciden");
        }
         */

        // Crear nuevo usuario
        User user = new User();
        user.setEmail(registerRequest.getEmail());
        user.setPasswordHash(passwordEncoder.encode(registerRequest.getPassword()));
        user.setName(registerRequest.getName());
        user.setRegistrationDate(LocalDateTime.now());
        user.setActive(true);

        // Guardar usuario
        User savedUser = userRepository.save(user);

        // Asignar rol (por defecto STUDENT)
        roleRepository.findByName(registerRequest.getRoleName())
                .ifPresent(role -> {
                    UserRole userRole = new UserRole();
                    userRole.setId(new UserRole.UserRoleId(savedUser.getId(), role.getId()));
                    userRole.setUser(savedUser);
                    userRole.setRole(role);
                    userRole.setAssignedDate(LocalDateTime.now());
                    userRole.setIsActive(true);
                    userRoleRepository.save(userRole);
                });

        return new AuthResponse(
                savedUser.getEmail(),
                savedUser.getName(),
                registerRequest.getRoleName(),
                "Registro exitoso. Ahora puedes iniciar sesión."
        );
    }

    @Override
    public void logout(String email) {
        // En una implementación con sesiones, aquí se invalidaría la sesión
        // Por ahora, solo registramos el logout
        System.out.println("Usuario " + email + " cerró sesión");
    }

    @Override
    public boolean isAuthenticated(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        return userOpt.isPresent() && userOpt.get().getActive();
    }
}