package com.icesi.activity.dto;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
@Data
public class UserResponseDto {
    private Long id;
    private String email;
    private String name;
    private Boolean active;
    private LocalDateTime registrationDate;
    private LocalDateTime lastAccess;
    private String profilePicture;
    private List<String> roles;
}