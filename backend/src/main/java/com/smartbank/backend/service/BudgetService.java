package com.smartbank.backend.service;

import com.smartbank.backend.dto.BudgetAlertDto;
import com.smartbank.backend.dto.BudgetDto;
import com.smartbank.backend.dto.CreateBudgetRequest;
import com.smartbank.backend.entity.*;
import com.smartbank.backend.exception.ApiException;
import com.smartbank.backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class BudgetService {

    private static final Pattern MONTH_FORMAT =
            Pattern.compile("^\\d{4}-(0[1-9]|1[0-2])$");

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal EIGHTY = BigDecimal.valueOf(80);
    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final BudgetRepository budgetRepository;
    private final BudgetAlertRepository alertRepository;
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;

    public BudgetService(BudgetRepository budgetRepository,
                         BudgetAlertRepository alertRepository,
                         TransactionRepository transactionRepository,
                         CategoryRepository categoryRepository,
                         UserRepository userRepository,
                         AccountRepository accountRepository) {

        this.budgetRepository = budgetRepository;
        this.alertRepository = alertRepository;
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
    }

    public static String currentMonth() {
        return YearMonth.now().toString();
    }

    // US15 : suivi des budgets du mois
    @Transactional(readOnly = true)
    public List<BudgetDto> list(Long userId, String month) {

        String m = resolveMonth(month);
        Map<Long, BigDecimal> spent = spentByCategory(userId, m);

        return budgetRepository
                .findByUserIdAndMonthOrderByIdAsc(userId, m)
                .stream()
                .map(b -> toDto(
                        b,
                        spent.getOrDefault(
                                b.getCategory().getId(),
                                ZERO
                        )
                ))
                .toList();
    }

    // US14 : définir un budget
    @Transactional
    public BudgetDto create(Long userId, CreateBudgetRequest request) {

        Category category = categoryRepository
                .findById(request.categoryId())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "Catégorie introuvable."
                ));

        // Salaire est une catégorie de revenu, pas une dépense
        if ("Salaire".equalsIgnoreCase(category.getName())) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La catégorie Salaire ne peut pas avoir un budget de dépense."
            );
        }

        if (budgetRepository.existsByUserIdAndCategoryIdAndMonth(
                userId,
                category.getId(),
                request.month()
        )) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Un budget existe déjà pour cette catégorie ce mois-ci. Modifiez-le."
            );
        }

        // Vérifier le total des budgets de ce mois
        validateAvailableBalance(userId, request.month(), request.amount(), null);

        Budget budget = new Budget();
        budget.setUser(userRepository.getReferenceById(userId));
        budget.setCategory(category);
        budget.setMonth(request.month());
        budget.setAmount(request.amount());

        budgetRepository.save(budget);

        evaluateAlerts(userId);

        return toDto(budget, spentFor(userId, budget));
    }

    // US14 : modifier le montant
    @Transactional
    public BudgetDto update(Long userId, Long id, BigDecimal amount) {

        Budget budget = findOwned(userId, id);

        if ("Salaire".equalsIgnoreCase(
                budget.getCategory().getName()
        )) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La catégorie Salaire ne peut pas avoir un budget de dépense."
            );
        }

        // Exclure l'ancien montant avant de vérifier le nouveau
        validateAvailableBalance(userId, budget.getMonth(), amount, id);

        budget.setAmount(amount);

        evaluateAlerts(userId);

        return toDto(budget, spentFor(userId, budget));
    }

    // US14 : supprimer un budget
    @Transactional
    public void delete(Long userId, Long id) {
        budgetRepository.delete(findOwned(userId, id));
    }

    // Vérifier que le total des budgets du mois ne dépasse pas le solde des comptes
    private void validateAvailableBalance(
            Long userId,
            String month,
            BigDecimal proposedAmount,
            Long excludedBudgetId
    ) {

        if (proposedAmount == null ||
                proposedAmount.compareTo(ZERO) <= 0) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Le montant du budget doit être supérieur à zéro."
            );
        }

        // Somme des budgets existants du même mois (chaque mois repart de zéro)
        BigDecimal existingBudgets = budgetRepository
                .findByUserIdAndMonthOrderByIdAsc(userId, month)
                .stream()
                .filter(b -> !"Salaire".equalsIgnoreCase(
                        b.getCategory().getName()
                ))
                .filter(b -> excludedBudgetId == null ||
                        !b.getId().equals(excludedBudgetId))
                .map(Budget::getAmount)
                .reduce(ZERO, BigDecimal::add);

        // Somme des soldes de tous les comptes de l'utilisateur
        BigDecimal totalBalance = accountRepository
                .findByUserIdOrderByIdAsc(userId)
                .stream()
                .map(Account::getBalance)
                .reduce(ZERO, BigDecimal::add);

        BigDecimal newTotal = existingBudgets.add(proposedAmount);

        // Refuser si le total des budgets dépasse le solde disponible
        if (newTotal.compareTo(totalBalance) > 0) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Budget refusé ! Le total de vos budgets de " + month + " (" +
                            newTotal +
                            " TND) dépasse le solde total de vos comptes (" +
                            totalBalance +
                            " TND)."
            );
        }
    }

    // US16 : historique des alertes
    @Transactional(readOnly = true)
    public List<BudgetAlertDto> history(Long userId) {

        return alertRepository
                .findByUserIdOrderByCreatedAtDescIdDesc(userId)
                .stream()
                .map(BudgetAlertDto::from)
                .toList();
    }

    // US16 : alertes à 80 % et 100 %
    @Transactional
    public void evaluateAlerts(Long userId) {

        String month = currentMonth();

        List<Budget> budgets = budgetRepository
                .findByUserIdAndMonthOrderByIdAsc(userId, month);

        if (budgets.isEmpty()) {
            return;
        }

        Map<Long, BigDecimal> spent =
                spentByCategory(userId, month);

        User user = userRepository.getReferenceById(userId);

        for (Budget b : budgets) {

            BigDecimal s = spent.getOrDefault(
                    b.getCategory().getId(),
                    ZERO
            );

            BudgetLevel level = levelOf(s, b.getAmount());

            int percent = s.multiply(HUNDRED)
                    .divide(b.getAmount(), 0, RoundingMode.HALF_UP)
                    .intValue();

            if (level != BudgetLevel.OK) {
                createIfMissing(
                        user,
                        b,
                        BudgetLevel.WARNING,
                        percent
                );
            }

            if (level == BudgetLevel.DANGER) {
                createIfMissing(
                        user,
                        b,
                        BudgetLevel.DANGER,
                        percent
                );
            }
        }
    }

    // ---------- Méthodes internes ----------

    private void createIfMissing(
            User user,
            Budget budget,
            BudgetLevel level,
            int percent
    ) {

        if (alertRepository.existsByBudgetIdAndLevel(
                budget.getId(),
                level
        )) {
            return;
        }

        BudgetAlert alert = new BudgetAlert();

        alert.setUser(user);
        alert.setBudgetId(budget.getId());
        alert.setCategoryName(
                budget.getCategory().getName()
        );
        alert.setMonth(budget.getMonth());
        alert.setLevel(level);
        alert.setPercent(percent);

        alertRepository.save(alert);
    }

    private Budget findOwned(Long userId, Long id) {

        return budgetRepository
                .findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "Budget introuvable."
                ));
    }

    private String resolveMonth(String month) {

        if (month == null || month.isBlank()) {
            return currentMonth();
        }

        if (!MONTH_FORMAT.matcher(month).matches()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Mois invalide (format AAAA-MM)."
            );
        }

        return month;
    }

    private BigDecimal spentFor(Long userId, Budget budget) {

        return spentByCategory(userId, budget.getMonth())
                .getOrDefault(
                        budget.getCategory().getId(),
                        ZERO
                );
    }

    private Map<Long, BigDecimal> spentByCategory(
            Long userId,
            String month
    ) {

        YearMonth ym = YearMonth.parse(month);

        Map<Long, BigDecimal> map = new HashMap<>();

        for (Object[] row :
                transactionRepository.expensesByCategory(
                        userId,
                        TransactionType.DEPENSE,
                        ym.atDay(1),
                        ym.atEndOfMonth()
                )) {

            map.put(
                    ((Number) row[0]).longValue(),
                    new BigDecimal(row[1].toString())
            );
        }

        return map;
    }

    private BudgetLevel levelOf(
            BigDecimal spent,
            BigDecimal amount
    ) {

        if (spent.compareTo(amount) >= 0) {
            return BudgetLevel.DANGER;
        }

        if (spent.multiply(HUNDRED)
                .compareTo(amount.multiply(EIGHTY)) >= 0) {
            return BudgetLevel.WARNING;
        }

        return BudgetLevel.OK;
    }

    private BudgetDto toDto(
            Budget b,
            BigDecimal spent
    ) {

        BigDecimal percent = spent.multiply(HUNDRED)
                .divide(b.getAmount(), 1, RoundingMode.HALF_UP);

        return new BudgetDto(
                b.getId(),
                b.getCategory().getId(),
                b.getCategory().getName(),
                b.getMonth(),
                b.getAmount(),
                spent,
                b.getAmount().subtract(spent),
                percent,
                levelOf(spent, b.getAmount()).name()
        );
    }
}
