package com.icesi.activity.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data @AllArgsConstructor
public class JwtResponseDto {
    private String token;
    private String type = "Bearer";
    private Long id;
    private String email;
    private String name;
    private List<String> roles;
    public JwtResponseDto(String token, Long id, String email, String name, List<String> roles) {
        this.token = token; this.id = id; this.email = email;
        this.name = name; this.roles = roles;
    }
}