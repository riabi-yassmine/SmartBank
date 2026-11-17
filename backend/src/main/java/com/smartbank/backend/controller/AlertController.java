package com.smartbank.backend.controller;

import com.smartbank.backend.dto.BudgetAlertDto;
import com.smartbank.backend.service.BudgetService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final BudgetService budgetService;

    public AlertController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @GetMapping
    public List<BudgetAlertDto> history(Authentication authentication) {
        return budgetService.history(Long.valueOf(authentication.getName()));
    }
}