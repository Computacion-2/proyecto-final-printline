package com.icesi.activity.controller;

import com.icesi.activity.model.Notification;
import com.icesi.activity.security.CustomUserDetails;
import com.icesi.activity.service.INotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationApiController {

    private final INotificationService notificationService;

    // GET /api/notifications
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Notification>> getAll() {
        return ResponseEntity.ok(notificationService.findAll());
    }

    // GET /api/notifications/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Notification> getById(@PathVariable Long id) {
        return notificationService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/notifications/my
    @GetMapping("/my")
    public ResponseEntity<List<Notification>> getMine(Authentication auth) {
        return ResponseEntity.ok(
                notificationService.findByRecipient(extractUserId(auth)));
    }

    // GET /api/notifications/my/unread
    @GetMapping("/my/unread")
    public ResponseEntity<List<Notification>> getUnread(Authentication auth) {
        return ResponseEntity.ok(
                notificationService.findUnreadByRecipient(extractUserId(auth)));
    }

    // GET /api/notifications/my/unread/count
    @GetMapping("/my/unread/count")
    public ResponseEntity<Map<String, Long>> countUnread(Authentication auth) {
        return ResponseEntity.ok(
                Map.of("unread", notificationService.countUnread(extractUserId(auth))));
    }

    // POST /api/notifications/my/read-all
    @PostMapping("/my/read-all")
    public ResponseEntity<Void> markAllRead(Authentication auth) {
        notificationService.markAllAsRead(extractUserId(auth));
        return ResponseEntity.ok().build();
    }

    // POST /api/notifications/{id}/read
    @PostMapping("/{id}/read")
    public ResponseEntity<Notification> markRead(@PathVariable Long id) {
        return ResponseEntity.ok(notificationService.markAsRead(id));
    }

    // POST /api/notifications  — ADMIN or TRAINER sends to a specific user
    // Body: { "recipientId": 2, "type": "ALERT", "title": "...", "content": "...", "priority": "HIGH" }
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<Notification> send(
            Authentication auth,
            @RequestBody Map<String, Object> body) {
        Long senderId   = extractUserId(auth);
        Long recipientId = Long.valueOf(body.get("recipientId").toString());
        String type      = body.getOrDefault("type", "GENERAL").toString();
        String title     = body.get("title").toString();
        String content   = body.get("content").toString();
        String priority  = body.getOrDefault("priority", "MEDIUM").toString();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(notificationService.send(recipientId, senderId, type, title, content, priority));
    }

    // POST /api/notifications/broadcast  — ADMIN only, sends to ALL active users
    // Body: { "type": "EVENT", "title": "...", "content": "...", "priority": "HIGH" }
    @PostMapping("/broadcast")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> broadcast(@RequestBody Map<String, Object> body) {
        String type     = body.getOrDefault("type", "GENERAL").toString();
        String title    = body.get("title").toString();
        String content  = body.get("content").toString();
        String priority = body.getOrDefault("priority", "MEDIUM").toString();

        notificationService.broadcastToAll(type, title, content, priority);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Notificación enviada a todos los usuarios activos"));
    }

    // DELETE /api/notifications/{id}
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        notificationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Long extractUserId(Authentication auth) {
        if (auth.getPrincipal() instanceof CustomUserDetails ud) return ud.getId();
        throw new RuntimeException("Usuario no autenticado");
    }
}