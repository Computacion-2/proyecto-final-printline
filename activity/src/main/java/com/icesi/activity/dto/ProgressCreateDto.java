package com.icesi.activity.dto;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class ProgressCreateDto {
    @NotNull private Long exerciseId;
    @NotNull private Long workoutSessionId;
    private Integer completedSets;
    private Integer completedReps;
    private Integer completedTime;
    private BigDecimal weightUsed;
    @Min(1) @Max(10)
    private Integer effortLevel;
    private String notesText;
    private Boolean isCompleted = false;
    private Integer heartRate;
    private BigDecimal distanceValue;
}