package com.icesi.activity.controller.api;

import com.icesi.activity.dto.*;
import com.icesi.activity.mapper.UserMapper;
import com.icesi.activity.model.User;
import com.icesi.activity.service.IUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserRestController {

    private final IUserService    userService;
    private final UserMapper      userMapper;
    private final PasswordEncoder passwordEncoder;

    /** GET /api/users — list all */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<UserResponseDto>> getAll() {
        return ResponseEntity.ok(userMapper.toDtoList(userService.getAllUsers()));
    }

    /** GET /api/users/{id} */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<UserResponseDto> getById(@PathVariable Long id) {
        User user = userService.getUserById(id)
                .orElseThrow(() -> new RuntimeException("Usuario con id " + id + " no encontrado"));
        return ResponseEntity.ok(userMapper.toDto(user));
    }

    /** GET /api/users/email/{email} */
    @GetMapping("/email/{email}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDto> getByEmail(@PathVariable String email) {
        User user = userService.getUserByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario con email " + email + " no encontrado"));
        return ResponseEntity.ok(userMapper.toDto(user));
    }

    /** POST /api/users */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDto> create(@Valid @RequestBody UserCreateDto dto) {
        User user = userMapper.toEntity(dto);
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        user.setRegistrationDate(LocalDateTime.now());
        user.setActive(true);
        User saved = userService.createUser(user, dto.getRoleName());
        return ResponseEntity.status(HttpStatus.CREATED).body(userMapper.toDto(saved));
    }

    /** PUT /api/users/{id} */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDto> update(@PathVariable Long id,
                                                  @RequestBody UserUpdateDto dto) {
        User patch = new User();
        patch.setName(dto.getName());
        patch.setProfilePicture(dto.getProfilePicture());
        return ResponseEntity.ok(userMapper.toDto(userService.updateUser(id, patch)));
    }

    /** DELETE /api/users/{id} — soft deactivate */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userService.deactivateUser(id);
        return ResponseEntity.noContent().build();
    }

    /** POST /api/users/{id}/activate */
    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDto> activate(@PathVariable Long id) {
        return ResponseEntity.ok(userMapper.toDto(userService.activateUser(id)));
    }

    /** PATCH /api/users/{id}/password */
    @PatchMapping("/{id}/password")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> updatePassword(@PathVariable Long id,
                                                              @RequestBody Map<String, String> body) {
        String newPass = body.get("password");
        if (newPass == null || newPass.length() < 8) {
            throw new RuntimeException("La contraseña debe tener al menos 8 caracteres");
        }
        userService.updateUserPassword(id, newPass);
        return ResponseEntity.ok(Map.of("message", "Contraseña actualizada correctamente"));
    }

    /** POST /api/users/{userId}/roles/{roleId} */
    @PostMapping("/{userId}/roles/{roleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDto> assignRole(@PathVariable Long userId,
                                                      @PathVariable Long roleId) {
        return ResponseEntity.ok(userMapper.toDto(userService.assignRoleToUser(userId, roleId)));
    }

    /** DELETE /api/users/{userId}/roles/{roleId} */
    @DeleteMapping("/{userId}/roles/{roleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> removeRole(@PathVariable Long userId, @PathVariable Long roleId) {
        userService.removeRoleFromUser(userId, roleId);
        return ResponseEntity.noContent().build();
    }

    /** GET /api/users/role/{roleName} */
    @GetMapping("/role/{roleName}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<UserResponseDto>> getByRole(@PathVariable String roleName) {
        return ResponseEntity.ok(userMapper.toDtoList(userService.getUsersByRole(roleName)));
    }

    /** GET /api/users/active */
    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<UserResponseDto>> getActive() {
        return ResponseEntity.ok(userMapper.toDtoList(userService.getActiveUsers()));
    }
}