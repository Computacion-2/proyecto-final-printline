package com.icesi.activity.dto;
import lombok.Data;
import java.time.LocalDateTime;
@Data
public class MessageResponseDto {
    private Long id;
    private String messageContent;
    private LocalDateTime sendDate;
    private Boolean readFlag;
    private LocalDateTime readDate;
    private Long senderId;
    private String senderName;
    private Long receiverId;
    private String receiverName;
    private Long parentMessageId;
}