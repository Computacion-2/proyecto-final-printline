package com.icesi.activity.dto;
import lombok.Data;
@Data
public class ExerciseUpdateDto {
    private String exerciseName;
    private String exerciseType;
    private String exerciseDesc;
    private Integer estimatedDuration;
    private String difficultyLevel;
    private String videoUrl;
    private String imageUrl;
    private Boolean isPredefined;
}