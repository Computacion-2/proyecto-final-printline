package com.icesi.activity.exception;

import com.icesi.activity.dto.ApiErrorDto;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Global exception handler for all REST endpoints (/api/**).
 * MVC controllers handle their own exceptions via RedirectAttributes.
 */
@RestControllerAdvice(basePackages = "com.icesi.activity.controller.api")
public class GlobalExceptionHandler {

    // ── 404 — Not Found ────────────────────────────────────────────────────────
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorDto> handleNotFound(
            ResourceNotFoundException ex, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), req);
    }

    // ── 400 — Business Rule Violation ─────────────────────────────────────────
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiErrorDto> handleBusiness(
            BusinessException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), req);
    }

    // ── 400 — Generic RuntimeException (from services) ────────────────────────
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiErrorDto> handleRuntimeException(
            RuntimeException ex, HttpServletRequest req) {
        String msg = ex.getMessage();

        // Map common service messages to 404
        if (msg != null && (msg.contains("no encontrado") || msg.contains("not found"))) {
            return build(HttpStatus.NOT_FOUND, msg, req);
        }
        // Map already-exists messages to 409
        if (msg != null && (msg.contains("ya está registrado") || msg.contains("ya existe")
                || msg.contains("ya tiene este rol activo"))) {
            return build(HttpStatus.CONFLICT, msg, req);
        }
        return build(HttpStatus.BAD_REQUEST, msg != null ? msg : "Error de negocio", req);
    }

    // ── 422 — Bean Validation failures ────────────────────────────────────────
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorDto> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest req) {

        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.toList());

        ApiErrorDto error = new ApiErrorDto(
                HttpStatus.UNPROCESSABLE_ENTITY.value(),
                "Validation Error",
                "La solicitud contiene campos inválidos",
                req.getRequestURI(),
                LocalDateTime.now(),
                details
        );
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(error);
    }

    // ── 400 — Type mismatch (e.g. string passed as Long) ──────────────────────
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorDto> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST,
                "Tipo inválido para el parámetro '" + ex.getName() + "'", req);
    }

    // ── 401 — Unauthenticated ──────────────────────────────────────────────────
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiErrorDto> handleAuth(
            AuthenticationException ex, HttpServletRequest req) {
        return build(HttpStatus.UNAUTHORIZED, "No autenticado: " + ex.getMessage(), req);
    }

    // ── 403 — Forbidden ───────────────────────────────────────────────────────
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorDto> handleAccess(
            AccessDeniedException ex, HttpServletRequest req) {
        return build(HttpStatus.FORBIDDEN, "Acceso denegado: no tienes permisos para esta acción", req);
    }

    // ── 500 — Unexpected ──────────────────────────────────────────────────────
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorDto> handleGeneral(
            Exception ex, HttpServletRequest req) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno del servidor", req);
    }

    // ── helper ────────────────────────────────────────────────────────────────
    private ResponseEntity<ApiErrorDto> build(HttpStatus status, String message,
                                              HttpServletRequest req) {
        ApiErrorDto error = new ApiErrorDto(
                status.value(), status.getReasonPhrase(), message, req.getRequestURI());
        return ResponseEntity.status(status).body(error);
    }
}