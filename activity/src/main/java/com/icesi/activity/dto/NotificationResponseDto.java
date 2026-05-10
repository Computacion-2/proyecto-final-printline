package com.icesi.activity.dto;
import lombok.Data;
import java.time.LocalDateTime;
@Data
public class NotificationResponseDto {
    private Long id;
    private String notificationType;
    private String notificationTitle;
    private String notificationContent;
    private LocalDateTime sendDate;
    private Boolean readFlag;
    private LocalDateTime readDate;
    private String priorityLevel;
    private Long recipientId;
    private String recipientName;
    private Long senderId;
    private String senderName;
}