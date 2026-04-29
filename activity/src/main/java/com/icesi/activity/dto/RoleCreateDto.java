package com.icesi.activity.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;
@Data
public class RoleCreateDto {
    @NotBlank(message = "El nombre del rol es requerido")
    private String name;
    private String description;
    @NotEmpty(message = "Debe tener al menos un permiso")
    private List<Long> permissionIds;
}