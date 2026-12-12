package com.example.lol.dto.auth;

import com.example.lol.entity.User;

import java.time.LocalDateTime;

public record UserView(
        Long id,
        String username,
        String displayName,
        String email,
        String role,
        boolean enabled,
        LocalDateTime createdAt
) {
    public static UserView from(User user) {
        return new UserView(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getEmail(),
                user.getRole().name(),
                user.isEnabled(),
                user.getCreatedAt()
        );
    }
}
