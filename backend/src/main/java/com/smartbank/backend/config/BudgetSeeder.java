package com.smartbank.backend.config;

import com.smartbank.backend.dto.CreateBudgetRequest;
import com.smartbank.backend.repository.BudgetRepository;
import com.smartbank.backend.repository.CategoryRepository;
import com.smartbank.backend.repository.UserRepository;
import com.smartbank.backend.service.BudgetService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Order(2)
public class BudgetSeeder implements CommandLineRunner {


    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final BudgetService budgetService;

    public BudgetSeeder(BudgetRepository budgetRepository,
                        UserRepository userRepository,
                        CategoryRepository categoryRepository,
                        BudgetService budgetService) {
        this.budgetRepository = budgetRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.budgetService = budgetService;
    }

    @Override
    public void run(String... args) {
        if (budgetRepository.count() > 0) {
            return;
        }
        seed("yassmine@test.tn", "Alimentation", "100.00");
        seed("yassmine@test.tn", "Transport", "50.00");
        seed("yassmine@test.tn", "Loisirs", "40.00");
        seed("yassmine@test.tn", "Factures", "150.00");
        seed("yassmine@test.tn", "Santé", "80.00");
        seed("ameni@test.tn", "Alimentation", "200.00");
    }

    // Budgets du mois en cours, comme les transactions de démonstration
    private void seed(String email, String categoryName, String amount) {
        userRepository.findByEmailIgnoreCase(email).ifPresent(user ->
                categoryRepository.findByName(categoryName).ifPresent(category ->
                        budgetService.create(user.getId(),
                                new CreateBudgetRequest(category.getId(), BudgetService.currentMonth(), new BigDecimal(amount)))));
    }
}