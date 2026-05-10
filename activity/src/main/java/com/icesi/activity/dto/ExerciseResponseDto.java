package com.icesi.activity.dto;
import lombok.Data;
@Data
public class ExerciseResponseDto {
    private Long id;
    private String exerciseName;
    private String exerciseType;
    private String exerciseDesc;
    private Integer estimatedDuration;
    private String difficultyLevel;
    private String videoUrl;
    private String imageUrl;
    private Boolean isActive;
    private Boolean isPredefined;
    private String createdByName;
    private Long createdById;
}