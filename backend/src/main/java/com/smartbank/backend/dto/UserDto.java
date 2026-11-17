package com.smartbank.backend.dto;

import com.smartbank.backend.entity.User;

import java.time.LocalDate;

public record UserDto(
        Long id,
        String name,
        String email,
        String role,
        boolean active,
        LocalDate createdAt
) {
    public static UserDto from(User user) {
        return new UserDto(user.getId(), user.getName(), user.getEmail(),
                user.getRole().name(), user.isActive(), user.getCreatedAt());
    }
}