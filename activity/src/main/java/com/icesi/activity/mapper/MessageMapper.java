package com.icesi.activity.mapper;

import com.icesi.activity.dto.MessageResponseDto;
import com.icesi.activity.model.Message;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;

@Mapper(componentModel = "spring")
public interface MessageMapper {

    @Mapping(target = "senderId",       source = "sender.id")
    @Mapping(target = "senderName",     source = "sender.name")
    @Mapping(target = "receiverId",     source = "receiver.id")
    @Mapping(target = "receiverName",   source = "receiver.name")
    @Mapping(target = "parentMessageId",source = "parentMessage.id")
    MessageResponseDto toDto(Message message);

    List<MessageResponseDto> toDtoList(List<Message> messages);
}