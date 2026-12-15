
package com.smartbank.backend.dto;

import java.math.BigDecimal;
import java.util.List;

public record ForecastDto(
        BigDecimal currentBalance,
        int horizonMonths,
        String method,
        String notice,
        BigDecimal mae,
        BigDecimal mse,
        BigDecimal rmse,
        int evaluationSamples,
        String evaluationNotice,
        List<ForecastPoint> forecasts
) {
    public record ForecastPoint(
            String month,
            BigDecimal predictedBalance
    ) {
    }
}
