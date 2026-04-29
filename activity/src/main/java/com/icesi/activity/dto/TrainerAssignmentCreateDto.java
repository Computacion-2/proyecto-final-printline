package com.icesi.activity.dto;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
@Data
public class TrainerAssignmentCreateDto {
    @NotNull private Long trainerId;
    @NotNull private Long userId;
    private String notesText;
}