package com.icesi.activity.dto;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
@Data
public class ExerciseCreateDto {
    @NotBlank private String exerciseName;
    @NotBlank private String exerciseType;
    @NotBlank private String exerciseDesc;
    private Integer estimatedDuration;
    @NotBlank private String difficultyLevel;
    private String videoUrl;
    private String imageUrl;
    private Boolean isPredefined = false;
}