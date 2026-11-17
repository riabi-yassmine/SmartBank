package com.smartbank.backend.controller;

import com.smartbank.backend.dto.DashboardSummaryDto;
import com.smartbank.backend.service.DashboardService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public DashboardSummaryDto summary(Authentication authentication,
                                       @RequestParam(required = false) String month) {
        return dashboardService.summary(Long.valueOf(authentication.getName()), month);
    }
}