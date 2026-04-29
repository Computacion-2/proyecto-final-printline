package com.icesi.activity.dto;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDate;
@Data
public class RoutineCreateDto {
    @NotBlank private String routineName;
    private String routineDesc;
    private Boolean isTemplate = false;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer weeklyFrequency;
}