package com.icesi.activity.dto;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class RoutineDetailDto {
    private Long id;
    private Integer orderNumber;
    private Integer repetitions;
    private Integer setsNumber;
    private String weekDay;
    private Integer restSeconds;
    private BigDecimal weightValue;
    private String notesText;
    private Long exerciseId;
    private String exerciseName;
    private String exerciseType;
}