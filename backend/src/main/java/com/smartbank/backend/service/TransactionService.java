package com.smartbank.backend.service;

import com.smartbank.backend.dto.RefreshResultDto;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final BudgetService budgetService;
    private final AnomalyService anomalyService;

    public TransactionService(TransactionRepository transactionRepository,
                              AccountRepository accountRepository,
                              BudgetService budgetService,
                              AnomalyService anomalyService) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.budgetService = budgetService;
        this.anomalyService = anomalyService;
    }

    // US05 + US10
    @Transactional(readOnly = true)
    public List<TransactionDto> search(Long userId, LocalDate from, LocalDate to,
                                       Long categoryId, TransactionType type) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "La date de début doit précéder la date de fin.");
        }
        return transactionRepository.search(userId, from, to, categoryId, type).stream()
                .map(TransactionDto::from)
                .toList();
    }

    // US07 : détail, seulement si la transaction appartient à l'utilisateur
    @Transactional(readOnly = true)
    public TransactionDto get(Long userId, Long id) {
        Transaction t = transactionRepository.findById(id)
                .filter(Transaction::isSynced)
                .filter(x -> x.getAccount().getUser() != null
                        && x.getAccount().getUser().getId().equals(userId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Transaction introuvable."));
        return TransactionDto.from(t);
    }

    // US08 : actualiser les soldes et les transactions
    @Transactional
    public RefreshResultDto refresh(Long userId) {
        List<Account> accounts = accountRepository.findByUserIdOrderByIdAsc(userId);
        if (accounts.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Aucun compte connecté à actualiser.");
        }

        List<Transaction> pending = transactionRepository.findByAccountUserIdAndSyncedFalse(userId);
        for (Transaction t : pending) {
            Account account = t.getAccount();
            BigDecimal delta = t.getType() == TransactionType.REVENU
                    ? t.getAmount()
                    : t.getAmount().negate();
            account.setBalance(account.getBalance().add(delta));
            t.setSynced(true);
        }

        // US16 : les nouvelles dépenses peuvent déclencher des alertes de budget
        budgetService.evaluateAlerts(userId);

        // US25 : les nouvelles transactions sont analysées par le module IA
        anomalyService.analyzeUser(userId);

        int count = pending.size();
        String message = count > 0
                ? "Données actualisées : " + count + " nouvelle(s) transaction(s)."
                : "Données actualisées : aucune nouvelle transaction.";
        return new RefreshResultDto(count, message, LocalDateTime.now());
    }
}