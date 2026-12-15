package com.smartbank.backend.controller;

import com.smartbank.backend.dto.AdminTransactionDto;
import com.smartbank.backend.dto.PageDto;
import com.smartbank.backend.service.AdminTransactionService;
import com.smartbank.backend.service.AnomalyService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Map;

// §A.10 + US33 : l'administrateur consulte les transactions et les alertes IA (rôle ADMIN, voir SecurityConfig)
@RestController
@RequestMapping("/api/admin")
public class AdminTransactionController {

    private final AdminTransactionService adminTransactionService;
    private final AnomalyService anomalyService;

    public AdminTransactionController(AdminTransactionService adminTransactionService,
                                      AnomalyService anomalyService) {
        this.adminTransactionService = adminTransactionService;
        this.anomalyService = anomalyService;
    }

    @GetMapping("/transactions")
    public PageDto<AdminTransactionDto> transactions(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String user,
            @RequestParam(required = false) Boolean suspicious,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return adminTransactionService.search(from, to, type, user, suspicious, page, size);
    }

    // US33 : relancer l'analyse IA de toute la plateforme
    @PostMapping("/anomalies/analyze")
    public Map<String, Object> analyze() {
        boolean ok = anomalyService.analyzeAll();
        return Map.of(
                "modelAvailable", ok,
                "message", ok ? "Analyse IA terminée." : "Service d'analyse IA injoignable : réessayez plus tard.");
    }
}
