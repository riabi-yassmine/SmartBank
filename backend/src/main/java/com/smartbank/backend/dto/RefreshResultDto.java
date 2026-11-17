package com.smartbank.backend.dto;

import java.time.LocalDateTime;

public record RefreshResultDto(int newTransactions, String message, LocalDateTime refreshedAt) {
}