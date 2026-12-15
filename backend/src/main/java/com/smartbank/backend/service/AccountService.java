package com.smartbank.backend.service;

import com.smartbank.backend.dto.AccountDto;
import com.smartbank.backend.dto.ConnectAccountRequest;
import com.smartbank.backend.entity.Account;
import com.smartbank.backend.entity.User;
import com.smartbank.backend.exception.ApiException;
import com.smartbank.backend.repository.AccountRepository;
import com.smartbank.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final BudgetService budgetService;
    private final AnomalyService anomalyService;

    public AccountService(AccountRepository accountRepository,
                          UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          BudgetService budgetService,
                          AnomalyService anomalyService) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.budgetService = budgetService;
        this.anomalyService = anomalyService;
    }

    // Comptes de l'utilisateur connecté uniquement
    @Transactional(readOnly = true)
    public List<AccountDto> myAccounts(Long userId) {
        return accountRepository.findByUserIdOrderByIdAsc(userId).stream()
                .map(AccountDto::from)
                .toList();
    }

    // US04 : connecter un compte fictif
    @Transactional
    public AccountDto connect(Long userId, ConnectAccountRequest request) {
        // 1. Les identifiants de test doivent correspondre à un compte de la banque choisie
        Account account = accountRepository
                .findByBankIdAndBankLoginIgnoreCase(request.bankId(), request.login().trim())
                .filter(a -> passwordEncoder.matches(request.password(), a.getBankPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Identifiants incorrects."));

        // 2. Le compte ne doit pas être déjà associé
        if (account.getUser() != null) {
            boolean mine = account.getUser().getId().equals(userId);
            throw new ApiException(HttpStatus.CONFLICT, mine
                    ? "Ce compte est déjà connecté à votre espace."
                    : "Ce compte est déjà associé à un autre utilisateur.");
        }

        // 3. Association au compte de l'utilisateur
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Utilisateur introuvable."));
        account.setUser(user);
        accountRepository.save(account);

        // US16 : les dépenses du compte connecté peuvent atteindre des budgets
        budgetService.evaluateAlerts(userId);
        anomalyService.analyzeUser(userId); // US25 : analyse IA du compte connecté

        return AccountDto.from(account);
    }
}