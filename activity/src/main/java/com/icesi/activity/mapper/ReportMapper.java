package com.icesi.activity.mapper;

import com.icesi.activity.dto.ReportResponseDto;
import com.icesi.activity.model.Report;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;

@Mapper(componentModel = "spring")
public interface ReportMapper {

    @Mapping(target = "userId",        source = "user.id")
    @Mapping(target = "userName",      source = "user.name")
    @Mapping(target = "createdById",   source = "createdBy.id")
    @Mapping(target = "createdByName", source = "createdBy.name")
    ReportResponseDto toDto(Report report);

    List<ReportResponseDto> toDtoList(List<Report> reports);
}