package com.smartbank.backend.service;

import com.smartbank.backend.dto.AdminDashboardDto;
import com.smartbank.backend.dto.AdminDashboardDto.CategoryStat;
import com.smartbank.backend.dto.AdminDashboardDto.MonthStat;
import com.smartbank.backend.dto.UserDto;
import com.smartbank.backend.entity.Role;
import com.smartbank.backend.entity.Transaction;
import com.smartbank.backend.entity.TransactionType;
import com.smartbank.backend.repository.AccountRepository;
import com.smartbank.backend.repository.TransactionRepository;
import com.smartbank.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminDashboardService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AdminDashboardService(UserRepository userRepository,
                                 AccountRepository accountRepository,
                                 TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    // US29 + US32 : statistiques de la plateforme
    @Transactional(readOnly = true)
    public AdminDashboardDto overview() {
        // ----- Utilisateurs -----
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByActive(true);
        long adminCount = userRepository.countByRole(Role.ADMIN);
        BigDecimal activePercent = totalUsers > 0
                ? BigDecimal.valueOf(activeUsers).multiply(HUNDRED)
                .divide(BigDecimal.valueOf(totalUsers), 1, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(1);
        List<UserDto> latestUsers = userRepository.findTop5ByOrderByCreatedAtDescIdDesc().stream()
                .map(UserDto::from)
                .toList();

        // ----- Comptes -----
        long connectedAccounts = accountRepository.countByUserIsNotNull();

        // ----- Transactions (seulement celles déjà récupérées) -----
        List<Transaction> txs = transactionRepository.findAll().stream()
                .filter(Transaction::isSynced)
                .toList();

        long incomeCount = txs.stream().filter(t -> t.getType() == TransactionType.REVENU).count();
        BigDecimal totalIncome = sum(txs, TransactionType.REVENU);
        BigDecimal totalExpenses = sum(txs, TransactionType.DEPENSE);
        BigDecimal totalAmount = txs.stream().map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal average = txs.isEmpty()
                ? BigDecimal.ZERO.setScale(2)
                : totalAmount.divide(BigDecimal.valueOf(txs.size()), 2, RoundingMode.HALF_UP);

        // US32 : transactions par catégorie
        List<CategoryStat> byCategory = txs.stream()
                .collect(Collectors.groupingBy(t -> t.getCategory().getName()))
                .entrySet().stream()
                .map(e -> new CategoryStat(e.getKey(), e.getValue().size(), total(e.getValue())))
                .sorted(Comparator.comparingLong(CategoryStat::count).reversed()
                        .thenComparing(CategoryStat::name))
                .toList();

        // US32 : transactions par mois (6 derniers mois)
        List<MonthStat> byMonth = txs.stream()
                .collect(Collectors.groupingBy(t -> YearMonth.from(t.getDate())))
                .entrySet().stream()
                .sorted(Map.Entry.<YearMonth, List<Transaction>>comparingByKey().reversed())
                .limit(6)
                .map(e -> new MonthStat(e.getKey().toString(), e.getValue().size(),
                        sum(e.getValue(), TransactionType.REVENU),
                        sum(e.getValue(), TransactionType.DEPENSE)))
                .toList();

        return new AdminDashboardDto(
                totalUsers, activeUsers, totalUsers - activeUsers, adminCount, totalUsers - adminCount,
                activePercent, connectedAccounts,
                txs.size(), incomeCount, txs.size() - incomeCount,
                totalIncome, totalExpenses, average,
                transactionRepository.countBySuspiciousTrue(), // US33 : signalées par l'IA
                latestUsers, byCategory, byMonth);
    }

    private BigDecimal sum(List<Transaction> list, TransactionType type) {
        return list.stream()
                .filter(t -> t.getType() == type)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal total(List<Transaction> list) {
        return list.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }
}