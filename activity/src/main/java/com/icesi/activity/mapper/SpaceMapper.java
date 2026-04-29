package com.icesi.activity.mapper;

import com.icesi.activity.dto.SpaceCreateDto;
import com.icesi.activity.dto.SpaceResponseDto;
import com.icesi.activity.model.Space;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;

@Mapper(componentModel = "spring")
public interface SpaceMapper {

    SpaceResponseDto toDto(Space space);

    @Mapping(target = "id",       ignore = true)
    @Mapping(target = "isActive", ignore = true)
    Space toEntity(SpaceCreateDto dto);

    List<SpaceResponseDto> toDtoList(List<Space> spaces);
}