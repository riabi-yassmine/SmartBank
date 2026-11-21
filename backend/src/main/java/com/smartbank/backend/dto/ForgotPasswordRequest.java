package com.smartbank.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordRequest(

        @NotBlank(message = "L'e-mail est obligatoire.")
        @Email(message = "Adresse e-mail invalide.")
        String email

) {}
