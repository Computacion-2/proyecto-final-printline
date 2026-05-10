package com.icesi.activity.dto;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
@Data
public class RoutineResponseDto {
    private Long id;
    private String routineName;
    private String routineDesc;
    private Boolean isTemplate;
    private LocalDateTime creationDate;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isActive;
    private Integer weeklyFrequency;
    private Long ownerId;
    private String ownerName;
    private Long createdById;
    private String createdByName;
    private List<RoutineDetailDto> details;
}