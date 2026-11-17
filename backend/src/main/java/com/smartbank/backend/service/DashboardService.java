package com.smartbank.backend.service;

import com.smartbank.backend.dto.BudgetDto;
import com.smartbank.backend.dto.DashboardSummaryDto;
import com.smartbank.backend.dto.DashboardSummaryDto.BalancePoint;
import com.smartbank.backend.dto.DashboardSummaryDto.CategoryExpense;
import com.smartbank.backend.dto.TransactionDto;
import com.smartbank.backend.entity.Account;
import com.smartbank.backend.entity.Transaction;
import com.smartbank.backend.entity.TransactionType;
import com.smartbank.backend.exception.ApiException;
import com.smartbank.backend.repository.AccountRepository;
import com.smartbank.backend.repository.TransactionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class DashboardService {

    private static final Pattern MONTH_FORMAT = Pattern.compile("^\\d{4}-(0[1-9]|1[0-2])$");
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final BudgetService budgetService;

    public DashboardService(AccountRepository accountRepository,
                            TransactionRepository transactionRepository,
                            BudgetService budgetService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.budgetService = budgetService;
    }

    // US11 + US12 + US13 : tableau de bord du client
    @Transactional(readOnly = true)
    public DashboardSummaryDto summary(Long userId, String monthParam) {
        YearMonth month = resolveMonth(monthParam);
        YearMonth previous = month.minusMonths(1);

        // US11 : solde total de tous les comptes connectés
        BigDecimal total = money(accountRepository.findByUserIdOrderByIdAsc(userId).stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        // Transactions déjà récupérées de l'utilisateur, la plus récente d'abord
        List<Transaction> all = transactionRepository.search(userId, null, null, null, null);
        List<Transaction> inMonth = inMonth(all, month);

        // US12 : revenus et dépenses du mois
        BigDecimal income = sum(inMonth, TransactionType.REVENU);
        BigDecimal expenses = sum(inMonth, TransactionType.DEPENSE);
        BigDecimal net = income.subtract(expenses);
        int incomeCount = (int) inMonth.stream().filter(t -> t.getType() == TransactionType.REVENU).count();

        // Comparaisons avec le mois précédent
        BigDecimal previousExpenses = sum(inMonth(all, previous), TransactionType.DEPENSE);
        BigDecimal balanceChange = ratio(net, balanceAtEndOf(total, all, previous));
        BigDecimal expensesChange = ratio(expenses.subtract(previousExpenses), previousExpenses);

        // Budget utilisé : total dépensé sur total des budgets du mois (null s'il n'y a pas de budget)
        List<BudgetDto> budgets = budgetService.list(userId, month.toString());
        BigDecimal budgetLimit = budgets.stream().map(BudgetDto::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal budgetSpent = budgets.stream().map(BudgetDto::spent).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal budgetUsed = ratio(budgetSpent, budgetLimit);

        // US13 : dépenses par catégorie avec pourcentage, la plus grande d'abord
        Map<Long, BigDecimal> totals = new LinkedHashMap<>();
        Map<Long, String> names = new HashMap<>();
        for (Transaction t : inMonth) {
            if (t.getType() == TransactionType.DEPENSE) {
                Long id = t.getCategory().getId();
                totals.merge(id, t.getAmount(), BigDecimal::add);
                names.putIfAbsent(id, t.getCategory().getName());
            }
        }
        List<CategoryExpense> byCategory = totals.entrySet().stream()
                .map(e -> new CategoryExpense(e.getKey(), names.get(e.getKey()), e.getValue(),
                        ratio(e.getValue(), expenses)))
                .sorted(Comparator.comparing(CategoryExpense::amount).reversed())
                .toList();

        // Évolution du solde sur 6 mois (fin de chaque mois)
        List<BalancePoint> evolution = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth m = month.minusMonths(i);
            evolution.add(new BalancePoint(m.toString(), balanceAtEndOf(total, all, m)));
        }

        // Transactions récentes
        List<TransactionDto> recent = all.stream().limit(5).map(TransactionDto::from).toList();

        return new DashboardSummaryDto(month.toString(), total, income, incomeCount, expenses, net,
                balanceChange, expensesChange, budgetUsed, byCategory, evolution, recent);
    }

    // ---------- Méthodes internes ----------

    private YearMonth resolveMonth(String month) {
        if (month == null || month.isBlank()) {
            return YearMonth.now();
        }
        if (!MONTH_FORMAT.matcher(month).matches()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Mois invalide (format AAAA-MM).");
        }
        return YearMonth.parse(month);
    }

    private List<Transaction> inMonth(List<Transaction> list, YearMonth month) {
        return list.stream().filter(t -> YearMonth.from(t.getDate()).equals(month)).toList();
    }

    private BigDecimal sum(List<Transaction> list, TransactionType type) {
        return money(list.stream()
                .filter(t -> t.getType() == type)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    private BigDecimal effect(Transaction t) {
        return t.getType() == TransactionType.REVENU ? t.getAmount() : t.getAmount().negate();
    }

    // Solde à la fin d'un mois = solde actuel moins l'effet des transactions postérieures
    private BigDecimal balanceAtEndOf(BigDecimal total, List<Transaction> all, YearMonth month) {
        LocalDate end = month.atEndOfMonth();
        BigDecimal after = all.stream()
                .filter(t -> t.getDate().isAfter(end))
                .map(this::effect)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return money(total.subtract(after));
    }

    // part / base en pourcentage (1 décimale), null si la base est nulle ou négative
    private BigDecimal ratio(BigDecimal part, BigDecimal base) {
        if (base == null || base.signum() <= 0) {
            return null;
        }
        return part.multiply(HUNDRED).divide(base, 1, RoundingMode.HALF_UP);
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}