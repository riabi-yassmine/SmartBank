package com.smartbank.backend.dto;

import jakarta.validation.constraints.NotNull;

public record UserStatusRequest(
        @NotNull(message = "Le statut est obligatoire.")
        Boolean active
) {
}