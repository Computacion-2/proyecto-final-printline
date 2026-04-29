package com.icesi.activity.dto;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Data
public class RecommendationResponseDto {
    private Long id;
    private String recommendationTitle;
    private String recommendationContent;
    private String recommendationType;
    private LocalDateTime recommendationDate;
    private Boolean readFlag;
    private LocalDateTime readDate;
    private LocalDate validUntilDate;
    private Long trainerId;
    private String trainerName;
    private Long userId;
    private String userName;
}