package com.smartbank.backend.dto;

import com.smartbank.backend.entity.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionDto(
        Long id,
        String reference,
        Long accountId,
        String accountName,
        String maskedNumber,
        String bankName,
        String type,
        BigDecimal amount,
        LocalDate date,
        String description,
        Long categoryId,
        String categoryName,
        boolean suspicious,
        String anomalyReason
) {
    public static TransactionDto from(Transaction t) {
        return new TransactionDto(
                t.getId(),
                String.format("TX-%06d", t.getId()),
                t.getAccount().getId(),
                t.getAccount().getName(),
                t.getAccount().getMaskedNumber(),
                t.getAccount().getBank().getName(),
                t.getType().name(),
                t.getAmount(),
                t.getDate(),
                t.getDescription(),
                t.getCategory().getId(),
                t.getCategory().getName(),
                t.isSuspicious(),
                t.getAnomalyReason());
    }
}