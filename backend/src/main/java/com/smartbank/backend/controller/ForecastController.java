
package com.smartbank.backend.controller;

import com.smartbank.backend.dto.ForecastDto;
import com.smartbank.backend.service.ForecastService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/forecast")
public class ForecastController {

    private final ForecastService forecastService;

    public ForecastController(ForecastService forecastService) {
        this.forecastService = forecastService;
    }

    @GetMapping
    public ForecastDto getForecast(Authentication authentication) {
        Long userId = Long.valueOf(authentication.getName());
        return forecastService.forecast(userId);
    }
}
