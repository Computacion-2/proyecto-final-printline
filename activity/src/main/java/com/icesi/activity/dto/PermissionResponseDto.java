package com.icesi.activity.dto;
import lombok.Data;
@Data
public class PermissionResponseDto {
    private Long id;
    private String permissionName;
    private String resourceName;
    private String actionName;
    private String descriptionText;
}