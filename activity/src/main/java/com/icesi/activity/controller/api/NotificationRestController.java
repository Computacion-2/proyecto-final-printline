package com.icesi.activity.controller.api;

import com.icesi.activity.dto.*;
import com.icesi.activity.mapper.NotificationMapper;
import com.icesi.activity.security.CustomUserDetails;
import com.icesi.activity.service.INotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Notificaciones", description = "Notificaciones del sistema — envío individual y broadcast")
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationRestController {

    private final INotificationService notificationService;
    private final NotificationMapper   mapper;

    @Operation(summary = "Mis notificaciones")
    @GetMapping("/my")
    public ResponseEntity<List<NotificationResponseDto>> getMine(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(mapper.toDtoList(notificationService.findByRecipient(uid)));
    }

    @Operation(summary = "Obtener notificación por ID")
    @GetMapping("/{id}")
    public ResponseEntity<NotificationResponseDto> getById(@PathVariable Long id) {
        var n = notificationService.findById(id)
                .orElseThrow(() -> new RuntimeException("Notificación con id " + id + " no encontrada"));
        return ResponseEntity.ok(mapper.toDto(n));
    }

    @Operation(summary = "Listar todas las notificaciones", description = "Solo ADMIN.")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<NotificationResponseDto>> getAll() {
        return ResponseEntity.ok(mapper.toDtoList(notificationService.findAll()));
    }

    @Operation(summary = "Mis notificaciones no leídas")
    @GetMapping("/my/unread")
    public ResponseEntity<List<NotificationResponseDto>> getUnread(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(mapper.toDtoList(notificationService.findUnreadByRecipient(uid)));
    }

    @Operation(summary = "Cantidad de notificaciones no leídas")
    @GetMapping("/my/unread/count")
    public ResponseEntity<Map<String, Long>> countUnread(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(Map.of("unread", notificationService.countUnread(uid)));
    }

    @Operation(summary = "Enviar notificación a un usuario")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<NotificationResponseDto> send(@Valid @RequestBody NotificationCreateDto dto,
                                                        Authentication auth) {
        Long sId = ((CustomUserDetails) auth.getPrincipal()).getId();
        var n = notificationService.send(dto.getRecipientId(), sId,
                dto.getNotificationType(), dto.getNotificationTitle(),
                dto.getNotificationContent(), dto.getPriorityLevel());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(n));
    }

    @Operation(summary = "Enviar notificación a todos los usuarios activos", description = "Solo ADMIN.")
    @PostMapping("/broadcast")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> broadcast(@RequestBody NotificationCreateDto dto) {
        notificationService.broadcastToAll(dto.getNotificationType(),
                dto.getNotificationTitle(), dto.getNotificationContent(), dto.getPriorityLevel());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Notificación enviada a todos los usuarios activos"));
    }

    @Operation(summary = "Marcar notificación como leída")
    @PostMapping("/{id}/read")
    public ResponseEntity<NotificationResponseDto> markRead(@PathVariable Long id) {
        return ResponseEntity.ok(mapper.toDto(notificationService.markAsRead(id)));
    }

    @Operation(summary = "Marcar todas mis notificaciones como leídas")
    @PostMapping("/my/read-all")
    public ResponseEntity<Void> markAllRead(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        notificationService.markAllAsRead(uid);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Eliminar notificación", description = "Solo ADMIN.")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        notificationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
