package com.icesi.activity.dto;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Data
public class ReportResponseDto {
    private Long id;
    private String reportTitle;
    private String reportType;
    private String reportFormat;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDateTime generationDate;
    private String fileUrl;
    private Boolean includeCharts;
    private Long userId;
    private String userName;
    private Long createdById;
    private String createdByName;
}