// RoutineDetailCreateDto.java
package com.icesi.activity.dto;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class RoutineDetailCreateDto {
    @NotNull private Long exerciseId;
    private Integer orderNumber;
    private Integer repetitions;
    private Integer setsNumber;
    private String weekDay = "LUNES";
    private Integer restSeconds;
    private BigDecimal weightValue;
    private String notesText;
}