package com.smartbank.backend.dto;

public record AuthResponse(String token, UserDto user) {
}