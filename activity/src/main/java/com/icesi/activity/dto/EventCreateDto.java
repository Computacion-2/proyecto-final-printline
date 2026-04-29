package com.icesi.activity.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data
public class EventCreateDto {
    @NotBlank private String eventName;
    @NotBlank private String eventDesc;
    @NotBlank private String eventType;
    @NotNull  private LocalDateTime eventDate;
    @NotNull  private Integer durationMinutes;
    private Integer maxCapacity;
    private Boolean requiresRegistration = true;
    private String imageUrl;
    private BigDecimal priceAmount;
    private Long spaceId;
}