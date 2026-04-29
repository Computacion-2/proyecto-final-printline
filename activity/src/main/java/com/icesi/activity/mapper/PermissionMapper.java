package com.icesi.activity.mapper;

import com.icesi.activity.dto.PermissionCreateDto;
import com.icesi.activity.dto.PermissionResponseDto;
import com.icesi.activity.model.SystemPermission;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;

@Mapper(componentModel = "spring")
public interface PermissionMapper {

    PermissionResponseDto toDto(SystemPermission permission);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "rolePermissions", ignore = true)
    SystemPermission toEntity(PermissionCreateDto dto);

    List<PermissionResponseDto> toDtoList(List<SystemPermission> permissions);
}