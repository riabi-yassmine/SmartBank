package com.smartbank.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Veuillez saisir votre e-mail.") String email,
        @NotBlank(message = "Veuillez saisir votre mot de passe.") String password
) {
}