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
import com.icesi.activity.dto.ApiErrorDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class JwtAuthEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper()
            .findAndRegisterModules(); // supports Java 8 date/time

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        ApiErrorDto error = new ApiErrorDto(
                401, "Unauthorized",
                "Acceso denegado: token JWT inválido, expirado o ausente",
                request.getRequestURI()
        );
        objectMapper.writeValue(response.getOutputStream(), error);
    }
}