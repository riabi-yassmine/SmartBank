package com.smartbank.backend.controller;

import com.smartbank.backend.dto.AuthResponse;
import com.smartbank.backend.dto.ChangePasswordRequest;
import com.smartbank.backend.dto.LoginRequest;
import com.smartbank.backend.dto.RegisterRequest;
import com.smartbank.backend.dto.UserDto;
import com.smartbank.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UserDto me(Authentication authentication) {
        return authService.me(Long.valueOf(authentication.getName()));
    }

    @PutMapping("/password")
    public Map<String, String> changePassword(Authentication authentication,
                                              @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(Long.valueOf(authentication.getName()), request);
        return Map.of("message", "Mot de passe modifié avec succès.");
    }
}