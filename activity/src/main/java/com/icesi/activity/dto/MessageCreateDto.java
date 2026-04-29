package com.icesi.activity.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
@Data
public class MessageCreateDto {
    @NotNull  private Long receiverId;
    @NotBlank private String messageContent;
}