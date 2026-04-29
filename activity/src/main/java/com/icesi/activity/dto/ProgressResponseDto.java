package com.icesi.activity.dto;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class ProgressResponseDto {
    private Long id;
    private Integer completedSets;
    private Integer completedReps;
    private Integer completedTime;
    private BigDecimal weightUsed;
    private Integer effortLevel;
    private String notesText;
    private Boolean isCompleted;
    private Integer heartRate;
    private BigDecimal distanceValue;
    private Long userId;
    private String userName;
    private Long exerciseId;
    private String exerciseName;
    private Long workoutSessionId;
}