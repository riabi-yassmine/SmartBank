package com.smartbank.backend.dto;

import com.smartbank.backend.entity.Account;

import java.math.BigDecimal;

public record AccountDto(
        Long id,
        Long bankId,
        String bankName,
        String name,
        String type,
        String maskedNumber,
        BigDecimal balance,
        String currency
) {
    public static AccountDto from(Account a) {
        return new AccountDto(
                a.getId(),
                a.getBank().getId(),
                a.getBank().getName(),
                a.getName(),
                a.getType().name(),
                a.getMaskedNumber(),
                a.getBalance(),
                a.getCurrency());
    }
}