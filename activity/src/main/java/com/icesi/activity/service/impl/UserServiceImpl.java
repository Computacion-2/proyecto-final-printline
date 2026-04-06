package com.icesi.activity.service.impl;

import com.icesi.activity.model.User;
import com.icesi.activity.model.Role;
import com.icesi.activity.model.UserRole;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.repository.RoleRepository;
import com.icesi.activity.repository.UserRoleRepository;
import com.icesi.activity.service.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements IUserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public User createUser(User user, String roleName) {
        // Validar que el email no exista
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        // Buscar el rol
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado: " + roleName));

        // Configurar fechas
        user.setRegistrationDate(LocalDateTime.now());
        user.setActive(true);

        // Guardar usuario
        User savedUser = userRepository.save(user);

        // Asignar rol (EVITAR USUARIOS SIN ROL)
        UserRole userRole = new UserRole();
        userRole.setId(new UserRole.UserRoleId(savedUser.getId(), role.getId()));
        userRole.setUser(savedUser);
        userRole.setRole(role);
        userRole.setAssignedDate(LocalDateTime.now());
        userRole.setIsActive(true);
        userRoleRepository.save(userRole);

        return savedUser;
    }

    @Override
    @Transactional
    public User updateUser(Long id, User userDetails) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        user.setName(userDetails.getName());
        user.setProfilePicture(userDetails.getProfilePicture());

        return userRepository.save(user);
    }

    @Override
    @Transactional
    public User updateUserPassword(Long id, String newPassword) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        return userRepository.save(user);
    }

    @Override
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public List<User> getUsersByRole(String roleName) {
        return userRepository.findAll().stream()
                .filter(user -> user.getUserRoles().stream()
                        .anyMatch(ur -> ur.getRole().getName().equals(roleName) && ur.getIsActive()))
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getUserRoles(Long userId) {
        return userRoleRepository.findByUserIdAndIsActiveTrue(userId).stream()
                .map(ur -> ur.getRole().getName())
                .collect(Collectors.toList());
    }

    @Override
    public List<User> getActiveUsers() {
        return userRepository.findAll().stream()
                .filter(User::getActive)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deactivateUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        user.setActive(false);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteUserPermanently(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    @Transactional
    public User activateUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        user.setActive(true);
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public User assignRoleToUser(Long userId, Long roleId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));

        // Verificar si ya tiene el rol activo
        UserRole.UserRoleId id = new UserRole.UserRoleId(userId, roleId);
        Optional<UserRole> existing = userRoleRepository.findById(id);

        if (existing.isPresent()) {
            UserRole userRole = existing.get();
            if (userRole.getIsActive()) {
                throw new RuntimeException("El usuario ya tiene este rol activo");
            } else {
                // Reactivar rol
                userRole.setIsActive(true);
                userRole.setAssignedDate(LocalDateTime.now());
                userRoleRepository.save(userRole);
            }
        } else {
            // Crear nueva asignación
            UserRole userRole = new UserRole();
            userRole.setId(id);
            userRole.setUser(user);
            userRole.setRole(role);
            userRole.setAssignedDate(LocalDateTime.now());
            userRole.setIsActive(true);
            userRoleRepository.save(userRole);
        }

        return user;
    }

    @Override
    @Transactional
    public void removeRoleFromUser(Long userId, Long roleId) {
        UserRole.UserRoleId id = new UserRole.UserRoleId(userId, roleId);
        UserRole userRole = userRoleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Asignación no encontrada"));

        userRole.setIsActive(false);
        userRoleRepository.save(userRole);
    }

    @Override
    public boolean hasRole(Long userId, String roleName) {
        return userRepository.existsByUserRoles_User_IdAndUserRoles_Role_NameAndUserRoles_IsActiveTrue(userId, roleName);
    }
}