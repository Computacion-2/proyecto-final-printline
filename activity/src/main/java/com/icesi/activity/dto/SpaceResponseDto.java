package com.icesi.activity.dto;
import lombok.Data;
import java.time.LocalTime;
@Data
public class SpaceResponseDto {
    private Long id;
    private String spaceName;
    private String spaceType;
    private String spaceLocation;
    private Integer capacityNum;
    private String equipmentDesc;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private Boolean isActive;
    private Boolean requiresBooking;
}