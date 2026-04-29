package com.icesi.activity.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
@Data @AllArgsConstructor
public class ApiErrorDto {
    private int status;
    private String error;
    private String message;
    private String path;
    private LocalDateTime timestamp;
    private List<String> details;
    public ApiErrorDto(int status, String error, String message, String path) {
        this(status, error, message, path, LocalDateTime.now(), null);
    }
}