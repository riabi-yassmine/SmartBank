package com.smartbank.backend.dto;

import com.smartbank.backend.entity.Transaction;
import com.smartbank.backend.entity.User;

import java.math.BigDecimal;
import java.time.LocalDate;

// §A.10 : transaction vue par l'administrateur (lecture seule)
public record AdminTransactionDto(
        Long id,
        String reference,
        LocalDate date,
        String type,
        BigDecimal amount,
        String description,
        String categoryName,
        String bankName,
        String maskedNumber,
        Long userId,
        String userName,
        String userEmail,
        boolean synced,
        boolean suspicious,
        String anomalyReason
) {
    public static AdminTransactionDto from(Transaction t) {
        User u = t.getAccount().getUser();
        return new AdminTransactionDto(
                t.getId(),
                String.format("TX-%06d", t.getId()),
                t.getDate(),
                t.getType().name(),
                t.getAmount(),
                t.getDescription(),
                t.getCategory().getName(),
                t.getAccount().getBank().getName(),
                t.getAccount().getMaskedNumber(),
                u != null ? u.getId() : null,
                u != null ? u.getName() : null,
                u != null ? u.getEmail() : null,
                t.isSynced(),
                t.isSuspicious(),
                t.getAnomalyReason());
    }
}
