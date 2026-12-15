package com.smartbank.backend.dto;

import java.util.List;

// US26 : transactions signalées « à vérifier » et qualité du modèle (précision / rappel)
public record AnomalyReportDto(
        boolean modelAvailable,
        String notice,
        String method,
        Double precision,
        Double recall,
        Double f1,
        String evaluationNotice,
        List<TransactionDto> transactions
) {
}
