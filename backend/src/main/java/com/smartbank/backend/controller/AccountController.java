package com.smartbank.backend.controller;

import com.smartbank.backend.dto.AccountDto;
import com.smartbank.backend.dto.ConnectAccountRequest;
import com.smartbank.backend.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public List<AccountDto> myAccounts(Authentication authentication) {
        return accountService.myAccounts(Long.valueOf(authentication.getName()));
    }

    @PostMapping("/connect")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountDto connect(Authentication authentication,
                              @Valid @RequestBody ConnectAccountRequest request) {
        return accountService.connect(Long.valueOf(authentication.getName()), request);
    }
}