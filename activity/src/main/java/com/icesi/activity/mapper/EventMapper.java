package com.icesi.activity.mapper;

import com.icesi.activity.dto.EventCreateDto;
import com.icesi.activity.dto.EventResponseDto;
import com.icesi.activity.model.Event;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;

@Mapper(componentModel = "spring")
public interface EventMapper {

    @Mapping(target = "createdById",   source = "createdBy.id")
    @Mapping(target = "createdByName", source = "createdBy.name")
    @Mapping(target = "spaceId",       source = "space.id")
    @Mapping(target = "spaceName",     source = "space.spaceName")
    EventResponseDto toDto(Event event);

    @Mapping(target = "id",              ignore = true)
    @Mapping(target = "creationDate",    ignore = true)
    @Mapping(target = "currentEnrolled", ignore = true)
    @Mapping(target = "eventStatus",     ignore = true)
    @Mapping(target = "createdBy",       ignore = true)
    @Mapping(target = "space",           ignore = true)
    @Mapping(target = "registrations",   ignore = true)
    Event toEntity(EventCreateDto dto);

    List<EventResponseDto> toDtoList(List<Event> events);
}