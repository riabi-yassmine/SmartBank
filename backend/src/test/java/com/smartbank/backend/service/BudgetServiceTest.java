package com.smartbank.backend.service;

import com.smartbank.backend.dto.CreateBudgetRequest;
import com.smartbank.backend.entity.Account;
import com.smartbank.backend.entity.Budget;
import com.smartbank.backend.entity.Category;
import com.smartbank.backend.exception.ApiException;
import com.smartbank.backend.repository.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// US14 : le total des budgets d'un mois ne peut pas dépasser le solde des comptes
class BudgetServiceTest {

    private final BudgetRepository budgetRepository = mock(BudgetRepository.class);
    private final BudgetAlertRepository alertRepository = mock(BudgetAlertRepository.class);
    private final TransactionRepository transactionRepository = mock(TransactionRepository.class);
    private final CategoryRepository categoryRepository = mock(CategoryRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final AccountRepository accountRepository = mock(AccountRepository.class);
    private final BudgetService service = new BudgetService(budgetRepository, alertRepository,
            transactionRepository, categoryRepository, userRepository, accountRepository);

    private final String month = YearMonth.now().toString();
    private final Category food = TestData.category(2, "Alimentation");
    private final Category transport = TestData.category(3, "Transport");

    private Budget budget(Category c, String m, String amount) {
        Budget b = new Budget();
        b.setId(c.getId() * 100);
        b.setCategory(c);
        b.setMonth(m);
        b.setAmount(new BigDecimal(amount));
        return b;
    }

    private void givenBalance(String balance, List<Budget> sameMonthBudgets) {
        Account account = TestData.account(TestData.user(1), balance);
        when(accountRepository.findByUserIdOrderByIdAsc(1L)).thenReturn(List.of(account));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(food));
        when(budgetRepository.findByUserIdAndMonthOrderByIdAsc(1L, month)).thenReturn(sameMonthBudgets);
        when(budgetRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.getReferenceById(anyLong())).thenReturn(TestData.user(1));
        when(transactionRepository.expensesByCategory(anyLong(), any(), any(), any())).thenReturn(List.of());
        when(alertRepository.existsByBudgetIdAndLevel(anyLong(), any())).thenReturn(false);
        when(budgetRepository.existsByUserIdAndCategoryIdAndMonth(anyLong(), anyLong(), anyString())).thenReturn(false);
    }

    @Test
    void refusesWhenMonthTotalExceedsBalance() {
        givenBalance("1000.00", List.of(budget(transport, month, "800.00")));

        assertThatThrownBy(() -> service.create(1L, new CreateBudgetRequest(2L, month, new BigDecimal("300.00"))))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining(month);
    }

    @Test
    void budgetsOfOtherMonthsAreNotCounted() {
        // Seuls les budgets du même mois sont renvoyés par la requête : 200 + 300 <= 1000
        givenBalance("1000.00", List.of(budget(transport, month, "200.00")));

        assertThatCode(() -> service.create(1L, new CreateBudgetRequest(2L, month, new BigDecimal("300.00"))))
                .doesNotThrowAnyException();
    }
}
