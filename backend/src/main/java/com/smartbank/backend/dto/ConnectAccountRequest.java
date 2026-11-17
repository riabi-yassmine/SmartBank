package com.smartbank.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ConnectAccountRequest(
        @NotNull(message = "Sélectionnez une banque.")
        Long bankId,

        @NotBlank(message = "Saisissez l'identifiant et le mot de passe.")
        String login,

        @NotBlank(message = "Saisissez l'identifiant et le mot de passe.")
        String password
) {
}