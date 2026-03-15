package com.icesi.activity.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "notification_type", nullable = false, length = 100)
    private String notificationType;

    @Column(name = "notification_title", nullable = false, length = 100)
    private String notificationTitle;

    @Column(name = "notification_content", nullable = false, length = 500)
    private String notificationContent;

    @Column(name = "send_date", nullable = false)
    private LocalDateTime sendDate;

    @Column(name = "read_flag", nullable = false)
    private Boolean readFlag = false;

    @Column(name = "read_date")
    private LocalDateTime readDate;

    @Column(name = "reference_id")
    private Long referenceId;

    @Column(name = "reference_type", length = 80)
    private String referenceType;

    @Column(name = "priority_level", nullable = false, length = 20)
    private String priorityLevel;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "recipient_user_id", nullable = false)
    private User recipient;

    @ManyToOne
    @JoinColumn(name = "sender_user_id")
    private User sender;
}