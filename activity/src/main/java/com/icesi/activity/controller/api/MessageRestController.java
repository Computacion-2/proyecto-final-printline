package com.icesi.activity.controller.api;

import com.icesi.activity.dto.*;
import com.icesi.activity.mapper.MessageMapper;
import com.icesi.activity.security.CustomUserDetails;
import com.icesi.activity.service.IMessageService;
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

@Tag(name = "Mensajes", description = "Mensajería directa entre usuarios con soporte de hilos")
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageRestController {

    private final IMessageService messageService;
    private final MessageMapper   mapper;

    @Operation(summary = "Bandeja de entrada del usuario autenticado")
    @GetMapping("/inbox")
    public ResponseEntity<List<MessageResponseDto>> inbox(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(mapper.toDtoList(messageService.findByReceiver(uid)));
    }

    @Operation(summary = "Mensajes enviados por el usuario autenticado")
    @GetMapping("/sent")
    public ResponseEntity<List<MessageResponseDto>> sent(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(mapper.toDtoList(messageService.findBySender(uid)));
    }

    @Operation(summary = "Obtener mensaje por ID")
    @GetMapping("/{id}")
    public ResponseEntity<MessageResponseDto> getById(@PathVariable Long id) {
        var msg = messageService.findById(id)
                .orElseThrow(() -> new RuntimeException("Mensaje con id " + id + " no encontrado"));
        return ResponseEntity.ok(mapper.toDto(msg));
    }

    @Operation(summary = "Listar todos los mensajes", description = "Solo ADMIN.")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<MessageResponseDto>> getAll() {
        return ResponseEntity.ok(mapper.toDtoList(messageService.findAll()));
    }

    @Operation(summary = "Hilo de conversación con otro usuario")
    @GetMapping("/conversation/{otherUserId}")
    public ResponseEntity<List<MessageResponseDto>> conversation(@PathVariable Long otherUserId,
                                                                 Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(mapper.toDtoList(messageService.findConversation(uid, otherUserId)));
    }

    @Operation(summary = "Cantidad de mensajes no leídos")
    @GetMapping("/unread/count")
    public ResponseEntity<Map<String, Long>> unreadCount(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(Map.of("unread", messageService.countUnread(uid)));
    }

    @Operation(summary = "Enviar mensaje a otro usuario")
    @PostMapping
    public ResponseEntity<MessageResponseDto> send(@Valid @RequestBody MessageCreateDto dto,
                                                   Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        var msg = messageService.send(uid, dto.getReceiverId(), dto.getMessageContent());
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(msg));
    }

    @Operation(summary = "Responder a un mensaje (hilo)")
    @PostMapping("/{id}/reply")
    public ResponseEntity<MessageResponseDto> reply(@PathVariable Long id,
                                                    @RequestBody Map<String, String> body,
                                                    Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        var reply = messageService.reply(id, uid, body.get("content"));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(reply));
    }

    @Operation(summary = "Marcar mensaje como leído")
    @PostMapping("/{id}/read")
    public ResponseEntity<MessageResponseDto> markRead(@PathVariable Long id) {
        return ResponseEntity.ok(mapper.toDto(messageService.markAsRead(id)));
    }

    @Operation(summary = "Eliminar mensaje", description = "Solo ADMIN.")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        messageService.delete(id);
        return ResponseEntity.noContent().build();
    }
}