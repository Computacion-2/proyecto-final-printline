package com.icesi.activity.mapper;

import com.icesi.activity.dto.RecommendationResponseDto;
import com.icesi.activity.model.Recommendation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;

@Mapper(componentModel = "spring")
public interface RecommendationMapper {

    @Mapping(target = "trainerId",   source = "trainer.id")
    @Mapping(target = "trainerName", source = "trainer.name")
    @Mapping(target = "userId",      source = "user.id")
    @Mapping(target = "userName",    source = "user.name")
    RecommendationResponseDto toDto(Recommendation rec);

    List<RecommendationResponseDto> toDtoList(List<Recommendation> recs);
}