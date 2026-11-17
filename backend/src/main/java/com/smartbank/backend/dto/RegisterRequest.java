package com.smartbank.backend.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Le nom est obligatoire.")
        @Size(max = 100, message = "Le nom est trop long.")
        String name,

        @NotBlank(message = "L'adresse e-mail est obligatoire.")
        @Email(message = "L'adresse e-mail n'est pas valide.")
        String email,

        @NotBlank(message = "Le mot de passe est obligatoire.")
        @Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).{8,}$",
                message = "Le mot de passe doit contenir au moins 8 caractères, avec des lettres et des chiffres.")
        String password,

        @AssertTrue(message = "Vous devez accepter les conditions générales d'utilisation.")
        boolean acceptCgu
) {
}