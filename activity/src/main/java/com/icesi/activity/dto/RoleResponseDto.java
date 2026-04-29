package com.icesi.activity.dto;
import lombok.Data;
import java.util.List;
@Data
public class RoleResponseDto {
    private Long id;
    private String name;
    private String description;
    private Boolean active;
    private List<String> permissions;
}