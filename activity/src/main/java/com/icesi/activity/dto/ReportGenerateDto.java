package com.icesi.activity.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
@Data
public class ReportGenerateDto {
    private Long userId;              // null = current user
    @NotBlank private String reportType;
    @NotNull  private LocalDate startDate;
    @NotNull  private LocalDate endDate;
    private Boolean includeCharts = true;
}