// ═══════════════════════════════════════════════════════
// Returns 401 JSON when authentication fails on /api/**
// Una API REST NO debe redirigir. Debe devolver un JSON con el error 401.
/*
HTTP/1.1 401 Unauthorized
Content-Type: application/json

{
    "status": 401,
    "error": "Unauthorized",
    "message": "Acceso denegado: token JWT inválido, expirado o ausente",
    "path": "/api/users",
    "timestamp": "2026-05-02T10:30:00",
    "details": null
}
 */
// Esto es lo que un cliente REST (Angular, React, móvil) espera.
// ═══════════════════════════════════════════════════════
package com.icesi.activity.security.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Returns a 401 JSON error body when a protected /api/** endpoint
 * is accessed without a valid JWT.
 * Uses a plain Map to avoid DTO dependency issues.
 */
@Component
public class JwtAuthEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    public JwtAuthEntryPoint() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status",    401);
        body.put("error",     "Unauthorized");
        body.put("message",   "Acceso denegado: token JWT inválido, expirado o ausente");
        body.put("path",      request.getRequestURI());
        body.put("timestamp", LocalDateTime.now().toString());

        objectMapper.writeValue(response.getOutputStream(), body);
    }
}