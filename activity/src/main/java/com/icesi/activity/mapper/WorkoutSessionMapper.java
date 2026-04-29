package com.icesi.activity.mapper;

import com.icesi.activity.dto.WorkoutSessionResponseDto;
import com.icesi.activity.model.WorkoutSession;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;

@Mapper(componentModel = "spring")
public interface WorkoutSessionMapper {

    @Mapping(target = "userId",      source = "user.id")
    @Mapping(target = "userName",    source = "user.name")
    @Mapping(target = "routineId",   source = "routine.id")
    @Mapping(target = "routineName", source = "routine.routineName")
    WorkoutSessionResponseDto toDto(WorkoutSession session);

    List<WorkoutSessionResponseDto> toDtoList(List<WorkoutSession> sessions);
}