package com.icesi.activity.controller;

import com.icesi.activity.model.Message;
import com.icesi.activity.security.CustomUserDetails;
import com.icesi.activity.service.IMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageApiController {

    private final IMessageService messageService;

    // GET /api/messages
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Message>> getAll() {
        return ResponseEntity.ok(messageService.findAll());
    }

    // GET /api/messages/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Message> getById(@PathVariable Long id) {
        return messageService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/messages/inbox  — messages received by current user
    @GetMapping("/inbox")
    public ResponseEntity<List<Message>> inbox(Authentication auth) {
        return ResponseEntity.ok(messageService.findByReceiver(extractUserId(auth)));
    }

    // GET /api/messages/sent  — messages sent by current user
    @GetMapping("/sent")
    public ResponseEntity<List<Message>> sent(Authentication auth) {
        return ResponseEntity.ok(messageService.findBySender(extractUserId(auth)));
    }

    // GET /api/messages/unread/count
    @GetMapping("/unread/count")
    public ResponseEntity<Map<String, Long>> unreadCount(Authentication auth) {
        return ResponseEntity.ok(
                Map.of("unread", messageService.countUnread(extractUserId(auth))));
    }

    // GET /api/messages/conversation/{otherUserId}
    @GetMapping("/conversation/{otherUserId}")
    public ResponseEntity<List<Message>> conversation(
            Authentication auth,
            @PathVariable Long otherUserId) {
        return ResponseEntity.ok(
                messageService.findConversation(extractUserId(auth), otherUserId));
    }

    // GET /api/messages/contacts  — IDs of users the current user has talked to
    @GetMapping("/contacts")
    public ResponseEntity<List<Long>> contacts(Authentication auth) {
        return ResponseEntity.ok(messageService.findContactIds(extractUserId(auth)));
    }

    // GET /api/messages/{id}/replies
    @GetMapping("/{id}/replies")
    public ResponseEntity<List<Message>> replies(@PathVariable Long id) {
        return ResponseEntity.ok(messageService.findReplies(id));
    }

    // POST /api/messages  — send a new message
    // Body: { "receiverId": 2, "content": "Hola!" }
    @PostMapping
    public ResponseEntity<Message> send(
            Authentication auth,
            @RequestBody Map<String, Object> body) {
        Long senderId   = extractUserId(auth);
        Long receiverId = Long.valueOf(body.get("receiverId").toString());
        String content  = body.get("content").toString();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(messageService.send(senderId, receiverId, content));
    }

    // POST /api/messages/{id}/reply
    // Body: { "content": "Respuesta..." }
    @PostMapping("/{id}/reply")
    public ResponseEntity<Message> reply(
            Authentication auth,
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(messageService.reply(id, extractUserId(auth), body.get("content")));
    }

    // POST /api/messages/{id}/read
    @PostMapping("/{id}/read")
    public ResponseEntity<Message> markRead(@PathVariable Long id) {
        return ResponseEntity.ok(messageService.markAsRead(id));
    }

    // DELETE /api/messages/{id}
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        messageService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Long extractUserId(Authentication auth) {
        if (auth.getPrincipal() instanceof CustomUserDetails ud) return ud.getId();
        throw new RuntimeException("Usuario no autenticado");
    }
}
