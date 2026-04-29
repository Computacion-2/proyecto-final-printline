package com.icesi.activity.mapper;

import com.icesi.activity.dto.RoleCreateDto;
import com.icesi.activity.dto.RoleResponseDto;
import com.icesi.activity.model.Role;
import com.icesi.activity.model.RolePermission;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface RoleMapper {

    @Mapping(target = "permissions", source = "rolePermissions", qualifiedByName = "rolePermsToNames")
    RoleResponseDto toDto(Role role);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "userRoles", ignore = true)
    @Mapping(target = "rolePermissions", ignore = true)
    Role toEntity(RoleCreateDto dto);

    List<RoleResponseDto> toDtoList(List<Role> roles);

    @Named("rolePermsToNames")
    default List<String> rolePermsToNames(List<RolePermission> rps) {
        if (rps == null) return List.of();
        return rps.stream()
                .map(rp -> rp.getPermission().getPermissionName())
                .collect(Collectors.toList());
    }
}