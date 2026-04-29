package com.icesi.activity.dto;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data
public class EventResponseDto {
    private Long id;
    private String eventName;
    private String eventDesc;
    private String eventType;
    private LocalDateTime eventDate;
    private Integer durationMinutes;
    private Integer maxCapacity;
    private Integer currentEnrolled;
    private String eventStatus;
    private Boolean requiresRegistration;
    private LocalDateTime creationDate;
    private String imageUrl;
    private BigDecimal priceAmount;
    private Long createdById;
    private String createdByName;
    private Long spaceId;
    private String spaceName;
}