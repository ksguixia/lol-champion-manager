package com.example.lol.dto.auth;

public record AuthResponse(String token, String tokenType, UserView user) {
    public static AuthResponse of(String token, UserView user) {
        return new AuthResponse(token, "Bearer", user);
    }
}
