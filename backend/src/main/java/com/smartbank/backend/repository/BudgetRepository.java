package com.smartbank.backend.repository;

import com.smartbank.backend.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    List<Budget> findByUserIdAndMonthOrderByIdAsc(Long userId, String month);

    boolean existsByUserIdAndCategoryIdAndMonth(Long userId, Long categoryId, String month);

    Optional<Budget> findByIdAndUserId(Long id, Long userId);
List<Budget> findByUserIdOrderByIdAsc(Long userId);}