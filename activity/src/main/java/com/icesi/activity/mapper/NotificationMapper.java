package com.icesi.activity.mapper;

import com.icesi.activity.dto.NotificationResponseDto;
import com.icesi.activity.model.Notification;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;

@Mapper(componentModel = "spring")
public interface NotificationMapper {

    @Mapping(target = "recipientId",   source = "recipient.id")
    @Mapping(target = "recipientName", source = "recipient.name")
    @Mapping(target = "senderId",      source = "sender.id")
    @Mapping(target = "senderName",    source = "sender.name")
    NotificationResponseDto toDto(Notification notification);

    List<NotificationResponseDto> toDtoList(List<Notification> notifications);
}