package com.icesi.activity.dto;
import lombok.Data;
import java.time.LocalDateTime;
@Data
public class TrainerAssignmentResponseDto {
    private Long id;
    private Long trainerId;
    private String trainerName;
    private Long userId;
    private String userName;
    private LocalDateTime assignmentDate;
    private LocalDateTime endDate;
    private Boolean isActive;
    private String notesText;
}