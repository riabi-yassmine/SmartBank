package com.smartbank.backend.config;

import com.smartbank.backend.service.AnomalyService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// Analyse IA des données existantes au démarrage (après les seeders).
// Si le service Python n'est pas encore lancé, l'analyse se fera à la prochaine actualisation.
@Component
@Order(3)
public class AnomalyStartupRunner implements CommandLineRunner {

    private final AnomalyService anomalyService;

    public AnomalyStartupRunner(AnomalyService anomalyService) {
        this.anomalyService = anomalyService;
    }

    @Override
    public void run(String... args) {
        anomalyService.analyzeAll();
    }
}
