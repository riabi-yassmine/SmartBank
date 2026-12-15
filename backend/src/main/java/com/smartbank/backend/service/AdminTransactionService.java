package com.smartbank.backend.service;

import com.smartbank.backend.dto.AdminTransactionDto;
import com.smartbank.backend.dto.PageDto;
import com.smartbank.backend.entity.TransactionType;
import com.smartbank.backend.exception.ApiException;
import com.smartbank.backend.repository.TransactionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

// §A.10 : suivi des transactions par l'administrateur (consultation seule)
@Service
public class AdminTransactionService {

    private static final int MAX_PAGE_SIZE = 100;

    private final TransactionRepository transactionRepository;

    public AdminTransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public PageDto<AdminTransactionDto> search(LocalDate from, LocalDate to, String type, String user,
                                               Boolean suspicious, int page, int size) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La date de début doit précéder la date de fin.");
        }
        TransactionType txType = null;
        if (type != null && !type.isBlank()) {
            try {
                txType = TransactionType.valueOf(type.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Type invalide (REVENU ou DEPENSE).");
            }
        }
        String userQuery = user == null || user.isBlank() ? null : user.trim();
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, MAX_PAGE_SIZE),
                Sort.by(Sort.Order.desc("date"), Sort.Order.desc("id")));

        return PageDto.of(
                transactionRepository.adminSearch(from, to, txType, suspicious, userQuery, pageable),
                AdminTransactionDto::from);
    }
}
