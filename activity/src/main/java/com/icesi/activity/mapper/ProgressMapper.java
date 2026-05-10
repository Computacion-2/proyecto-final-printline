package com.icesi.activity.mapper;

import com.icesi.activity.dto.ProgressResponseDto;
import com.icesi.activity.model.Progress;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;

@Mapper(componentModel = "spring")
public interface ProgressMapper {

    @Mapping(target = "userId",           source = "user.id")
    @Mapping(target = "userName",         source = "user.name")
    @Mapping(target = "exerciseId",       source = "exercise.id")
    @Mapping(target = "exerciseName",     source = "exercise.exerciseName")
    @Mapping(target = "workoutSessionId", source = "workoutSession.id")
    ProgressResponseDto toDto(Progress progress);

    List<ProgressResponseDto> toDtoList(List<Progress> progresses);
}