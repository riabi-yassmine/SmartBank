package com.smartbank.backend.controller;

import com.smartbank.backend.dto.RefreshResultDto;
import com.smartbank.backend.dto.TransactionDto;
import com.smartbank.backend.entity.TransactionType;
import com.smartbank.backend.service.TransactionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public List<TransactionDto> list(
            Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) TransactionType type) {
        return transactionService.search(userId(authentication), from, to, categoryId, type);
    }

    @GetMapping("/{id}")
    public TransactionDto get(Authentication authentication, @PathVariable Long id) {
        return transactionService.get(userId(authentication), id);
    }

    @PostMapping("/refresh")
    public RefreshResultDto refresh(Authentication authentication) {
        return transactionService.refresh(userId(authentication));
    }

    private Long userId(Authentication authentication) {
        return Long.valueOf(authentication.getName());
    }
}