package com.icesi.activity.dto;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Data
public class WorkoutSessionResponseDto {
    private Long id;
    private LocalDate sessionDate;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String notesText;
    private Long userId;
    private String userName;
    private Long routineId;
    private String routineName;
}