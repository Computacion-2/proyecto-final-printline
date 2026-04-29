package com.icesi.activity.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
@Data
public class RecommendationCreateDto {
    @NotNull  private Long userId;
    @NotBlank private String recommendationTitle;
    @NotBlank private String recommendationContent;
    private String recommendationType = "GENERAL";
    private LocalDate validUntilDate;
}