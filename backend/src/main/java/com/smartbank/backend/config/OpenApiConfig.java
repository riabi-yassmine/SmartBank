package com.smartbank.backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// BNF 3.6 : documentation de l'API REST (Swagger UI sur /swagger-ui.html)
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI smartBankOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("SmartBank API")
                        .version("1.0")
                        .description("API REST de SmartBank : authentification, comptes fictifs, transactions, "
                                + "budgets, tableau de bord, IA (prévision, anomalies, habitudes) et administration. "
                                + "Cliquez sur « Authorize » et collez le jeton renvoyé par /api/auth/login."))
                .components(new Components().addSecuritySchemes("bearer",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearer"));
    }
}
