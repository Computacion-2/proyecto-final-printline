package com.icesi.activity.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
@Data
public class NotificationCreateDto {
    @NotNull  private Long recipientId;
    @NotBlank private String notificationTitle;
    @NotBlank private String notificationContent;
    private String notificationType = "GENERAL";
    private String priorityLevel    = "MEDIUM";
}