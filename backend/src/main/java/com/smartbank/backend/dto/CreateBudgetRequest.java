package com.smartbank.backend.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateBudgetRequest(
        @NotNull(message = "Sélectionnez une catégorie.")
        Long categoryId,

        @NotBlank(message = "Le mois est obligatoire.")
        @Pattern(regexp = "^\\d{4}-(0[1-9]|1[0-2])$", message = "Mois invalide (format AAAA-MM).")
        String month,

        @NotNull(message = "Le montant est obligatoire.")
        @DecimalMin(value = "0.01", message = "Le montant doit être supérieur à 0.")
        @Digits(integer = 10, fraction = 2, message = "Montant invalide.")
        BigDecimal amount
) {
}