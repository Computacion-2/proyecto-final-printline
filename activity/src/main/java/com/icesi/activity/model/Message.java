package com.icesi.activity.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "message_content", nullable = false, length = 2000)
    private String messageContent;

    @Column(name = "send_date", nullable = false)
    private LocalDateTime sendDate;

    @Column(name = "read_flag", nullable = false)
    private Boolean readFlag = false;

    @Column(name = "read_date")
    private LocalDateTime readDate;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "sender_user_id", nullable = false)
    private User sender;

    @ManyToOne
    @JoinColumn(name = "receiver_user_id", nullable = false)
    private User receiver;

    @ManyToOne
    @JoinColumn(name = "parent_message_id")
    private Message parentMessage;
}