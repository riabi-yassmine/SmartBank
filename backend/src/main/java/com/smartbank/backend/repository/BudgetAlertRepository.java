package com.smartbank.backend.repository;

import com.smartbank.backend.entity.BudgetAlert;
import com.smartbank.backend.entity.BudgetLevel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BudgetAlertRepository extends JpaRepository<BudgetAlert, Long> {

    List<BudgetAlert> findByUserIdOrderByCreatedAtDescIdDesc(Long userId);

    boolean existsByBudgetIdAndLevel(Long budgetId, BudgetLevel level);
}