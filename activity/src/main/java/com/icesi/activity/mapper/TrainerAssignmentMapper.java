package com.icesi.activity.mapper;

import com.icesi.activity.dto.TrainerAssignmentResponseDto;
import com.icesi.activity.model.TrainerAssignment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;

@Mapper(componentModel = "spring")
public interface TrainerAssignmentMapper {

    @Mapping(target = "trainerId",   source = "trainer.id")
    @Mapping(target = "trainerName", source = "trainer.name")
    @Mapping(target = "userId",      source = "user.id")
    @Mapping(target = "userName",    source = "user.name")
    TrainerAssignmentResponseDto toDto(TrainerAssignment ta);

    List<TrainerAssignmentResponseDto> toDtoList(List<TrainerAssignment> list);
}