package com.icesi.activity.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data
public class EventUpdateDto {
    private String eventName;
    private String eventDesc;
    private String eventType;
    private LocalDateTime eventDate;
    private Integer durationMinutes;
    private Integer maxCapacity;
    private String eventStatus;
    private Boolean requiresRegistration;
    private String imageUrl;
    private BigDecimal priceAmount;
}