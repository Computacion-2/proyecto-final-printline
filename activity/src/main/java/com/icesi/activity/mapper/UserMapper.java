package com.icesi.activity.mapper;

import com.icesi.activity.dto.UserCreateDto;
import com.icesi.activity.dto.UserResponseDto;
import com.icesi.activity.model.User;
import com.icesi.activity.model.UserRole;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "roles", source = "userRoles", qualifiedByName = "userRolesToNames")
    UserResponseDto toDto(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "registrationDate", ignore = true)
    @Mapping(target = "lastAccess", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "userRoles", ignore = true)
    @Mapping(target = "createdExercises", ignore = true)
    @Mapping(target = "ownedRoutines", ignore = true)
    @Mapping(target = "createdRoutines", ignore = true)
    @Mapping(target = "workoutSessions", ignore = true)
    @Mapping(target = "progresses", ignore = true)
    @Mapping(target = "eventRegistrations", ignore = true)
    @Mapping(target = "receivedNotifications", ignore = true)
    @Mapping(target = "sentNotifications", ignore = true)
    @Mapping(target = "sentMessages", ignore = true)
    @Mapping(target = "receivedMessages", ignore = true)
    @Mapping(target = "trainerAssignments", ignore = true)
    @Mapping(target = "userAssignments", ignore = true)
    @Mapping(target = "trainerRecommendations", ignore = true)
    @Mapping(target = "userRecommendations", ignore = true)
    @Mapping(target = "reports", ignore = true)
    @Mapping(target = "generatedReports", ignore = true)
    @Mapping(target = "createdEvents", ignore = true)
    User toEntity(UserCreateDto dto);

    List<UserResponseDto> toDtoList(List<User> users);

    @Named("userRolesToNames")
    default List<String> userRolesToNames(List<UserRole> userRoles) {
        if (userRoles == null) return List.of();
        return userRoles.stream()
                .filter(UserRole::getIsActive)
                .map(ur -> ur.getRole().getName())
                .collect(Collectors.toList());
    }
}