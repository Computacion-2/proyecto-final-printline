package com.icesi.activity.dto;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
@Data
public class PermissionCreateDto {
    @NotBlank private String permissionName;
    @NotBlank private String resourceName;
    @NotBlank private String actionName;
    private String descriptionText;
}