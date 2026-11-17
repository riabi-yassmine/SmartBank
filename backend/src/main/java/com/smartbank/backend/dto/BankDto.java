package com.smartbank.backend.dto;

import com.smartbank.backend.entity.Bank;

public record BankDto(Long id, String name, String description) {

    public static BankDto from(Bank bank) {
        return new BankDto(bank.getId(), bank.getName(), bank.getDescription());
    }
}