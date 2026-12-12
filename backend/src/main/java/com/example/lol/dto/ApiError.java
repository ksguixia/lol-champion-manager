package com.example.lol.dto;

import java.time.LocalDateTime;
import java.util.Map;

public record ApiError(String message, Map<String, String> errors, LocalDateTime timestamp) {
    public static ApiError of(String message) {
        return new ApiError(message, null, LocalDateTime.now());
    }

    public static ApiError of(String message, Map<String, String> errors) {
        return new ApiError(message, errors, LocalDateTime.now());
    }
}
