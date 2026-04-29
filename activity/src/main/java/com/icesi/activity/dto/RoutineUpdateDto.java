package com.icesi.activity.dto;
import lombok.Data;
import java.time.LocalDate;
@Data
public class RoutineUpdateDto {
    private String routineName;
    private String routineDesc;
    private Integer weeklyFrequency;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isTemplate;
}