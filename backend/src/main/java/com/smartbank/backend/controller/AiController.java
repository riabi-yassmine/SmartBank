package com.smartbank.backend.controller;

import com.smartbank.backend.dto.AnomalyReportDto;
import com.smartbank.backend.dto.InsightsDto;
import com.smartbank.backend.service.AnomalyService;
import com.smartbank.backend.service.InsightService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// E6 : alertes IA et analyse des habitudes (la prévision reste sur /api/forecast)
@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AnomalyService anomalyService;
    private final InsightService insightService;

    public AiController(AnomalyService anomalyService, InsightService insightService) {
        this.anomalyService = anomalyService;
        this.insightService = insightService;
    }

    // US26 : transactions inhabituelles à vérifier
    @GetMapping("/anomalies")
    public AnomalyReportDto anomalies(Authentication authentication) {
        return anomalyService.report(Long.valueOf(authentication.getName()));
    }

    // CDC §6 : habitudes de dépenses et recommandations
    @GetMapping("/insights")
    public InsightsDto insights(Authentication authentication) {
        return insightService.insights(Long.valueOf(authentication.getName()));
    }
}
