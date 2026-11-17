package com.smartbank.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ChangePasswordRequest(
        @NotBlank(message = "Le mot de passe actuel est obligatoire.")
        String currentPassword,

        @NotBlank(message = "Le nouveau mot de passe est obligatoire.")
        @Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).{8,}$",
                message = "Le mot de passe doit contenir au moins 8 caractères, avec des lettres et des chiffres.")
        String newPassword
) {
}