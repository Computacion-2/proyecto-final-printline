package com.icesi.activity.mapper;

import com.icesi.activity.dto.ExerciseCreateDto;
import com.icesi.activity.dto.ExerciseResponseDto;
import com.icesi.activity.model.Exercise;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;

@Mapper(componentModel = "spring")
public interface ExerciseMapper {

    @Mapping(target = "createdByName", source = "createdBy.name")
    @Mapping(target = "createdById",   source = "createdBy.id")
    ExerciseResponseDto toDto(Exercise exercise);

    @Mapping(target = "id",            ignore = true)
    @Mapping(target = "isActive",      ignore = true)
    @Mapping(target = "createdBy",     ignore = true)
    @Mapping(target = "routineDetails",ignore = true)
    @Mapping(target = "progresses",    ignore = true)
    Exercise toEntity(ExerciseCreateDto dto);

    List<ExerciseResponseDto> toDtoList(List<Exercise> exercises);
}