package com.smartbank.backend.controller;

import com.smartbank.backend.dto.BudgetAmountRequest;
import com.smartbank.backend.dto.BudgetDto;
import com.smartbank.backend.dto.CreateBudgetRequest;
import com.smartbank.backend.service.BudgetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @GetMapping
    public List<BudgetDto> list(Authentication authentication,
                                @RequestParam(required = false) String month) {
        return budgetService.list(userId(authentication), month);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BudgetDto create(Authentication authentication,
                            @Valid @RequestBody CreateBudgetRequest request) {
        return budgetService.create(userId(authentication), request);
    }

    @PutMapping("/{id}")
    public BudgetDto update(Authentication authentication, @PathVariable Long id,
                            @Valid @RequestBody BudgetAmountRequest request) {
        return budgetService.update(userId(authentication), id, request.amount());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication authentication, @PathVariable Long id) {
        budgetService.delete(userId(authentication), id);
    }

    private Long userId(Authentication authentication) {
        return Long.valueOf(authentication.getName());
    }
}