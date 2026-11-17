package com.smartbank.backend.repository;

import com.smartbank.backend.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    List<Account> findByUserIdOrderByIdAsc(Long userId);

    Optional<Account> findByBankIdAndBankLoginIgnoreCase(Long bankId, String bankLogin);

    // US29 : comptes connectés à un utilisateur
    long countByUserIsNotNull();
}