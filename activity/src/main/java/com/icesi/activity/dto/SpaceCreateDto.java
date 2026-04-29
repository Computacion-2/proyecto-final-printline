package com.icesi.activity.dto;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalTime;
@Data
public class SpaceCreateDto {
    @NotBlank private String spaceName;
    @NotBlank private String spaceType;
    @NotBlank private String spaceLocation;
    private Integer capacityNum;
    private String equipmentDesc;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private Boolean requiresBooking = false;
}