package com.icesi.activity.mapper;

import com.icesi.activity.dto.RoutineCreateDto;
import com.icesi.activity.dto.RoutineDetailDto;
import com.icesi.activity.dto.RoutineResponseDto;
import com.icesi.activity.model.Routine;
import com.icesi.activity.model.RoutineDetail;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;

@Mapper(componentModel = "spring")
public interface RoutineMapper {

    @Mapping(target = "ownerId",       source = "owner.id")
    @Mapping(target = "ownerName",     source = "owner.name")
    @Mapping(target = "createdById",   source = "createdBy.id")
    @Mapping(target = "createdByName", source = "createdBy.name")
    @Mapping(target = "details",       source = "details")
    RoutineResponseDto toDto(Routine routine);

    @Mapping(target = "id",             ignore = true)
    @Mapping(target = "creationDate",   ignore = true)
    @Mapping(target = "isActive",       ignore = true)
    @Mapping(target = "owner",          ignore = true)
    @Mapping(target = "createdBy",      ignore = true)
    @Mapping(target = "details",        ignore = true)
    @Mapping(target = "workoutSessions",ignore = true)
    Routine toEntity(RoutineCreateDto dto);

    @Mapping(target = "exerciseId",   source = "exercise.id")
    @Mapping(target = "exerciseName", source = "exercise.exerciseName")
    @Mapping(target = "exerciseType", source = "exercise.exerciseType")
    RoutineDetailDto detailToDto(RoutineDetail detail);

    List<RoutineResponseDto> toDtoList(List<Routine> routines);
}