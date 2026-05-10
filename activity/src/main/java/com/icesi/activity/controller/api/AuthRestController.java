package com.icesi.activity.controller.api;

import com.icesi.activity.dto.*;
import com.icesi.activity.model.User;
import com.icesi.activity.security.CustomUserDetails;
import com.icesi.activity.security.jwt.JwtUtils;
import com.icesi.activity.service.IAuthService;
import com.icesi.activity.service.IUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Auth", description = "Autenticación JWT y registro de usuarios")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthRestController {

    private final AuthenticationManager authManager;
    private final JwtUtils              jwtUtils;
    private final IAuthService          authService;
    private final IUserService          userService;

    /**
     * POST /api/auth/login
     * Returns a JWT token on successful authentication.
     */
    @Operation(summary = "Iniciar sesión", description = "Devuelve un token JWT Bearer.", security = {})
    @PostMapping("/login")
    public ResponseEntity<JwtResponseDto> login(@Valid @RequestBody LoginRequestDto dto) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(auth);
        String token = jwtUtils.generateToken(auth);

        CustomUserDetails principal = (CustomUserDetails) auth.getPrincipal();
        List<String> roles = principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .collect(Collectors.toList());

        return ResponseEntity.ok(new JwtResponseDto(
                token,
                principal.getId(),
                principal.getUsername(),
                principal.getName(),
                roles
        ));
    }

    /**
     * POST /api/auth/register
     * Registers a new user and returns JWT immediately.
     */
    @Operation(summary = "Registrar usuario", description = "Crea una cuenta y devuelve un token JWT.", security = {})
    @PostMapping("/register")
    public ResponseEntity<JwtResponseDto> register(@Valid @RequestBody RegisterRequestDto dto) {
        // Delegate to existing service (reuses AuthServiceImpl logic)
        RegisterRequest req = new RegisterRequest();
        req.setEmail(dto.getEmail());
        req.setPassword(dto.getPassword());
        req.setName(dto.getName());
        req.setRoleName(dto.getRoleName());

        authService.register(req);

        // Auto-login after registration
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(auth);
        String token = jwtUtils.generateToken(auth);

        CustomUserDetails principal = (CustomUserDetails) auth.getPrincipal();
        List<String> roles = principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .collect(Collectors.toList());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new JwtResponseDto(token, principal.getId(),
                        principal.getUsername(), principal.getName(), roles));
    }

    /**
     * GET /api/auth/me
     * Returns the current authenticated user profile.
     */
    @Operation(summary = "Perfil del usuario autenticado", description = "Requiere token JWT válido.")
    @GetMapping("/me")
    public ResponseEntity<UserResponseDto> me(Authentication authentication) {
        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        User user = userService.getUserById(principal.getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        UserResponseDto dto = new UserResponseDto();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setName(user.getName());
        dto.setActive(user.getActive());
        dto.setRegistrationDate(user.getRegistrationDate());
        dto.setLastAccess(user.getLastAccess());
        dto.setProfilePicture(user.getProfilePicture());
        dto.setRoles(userService.getUserRoles(user.getId()));

        return ResponseEntity.ok(dto);
    }
}