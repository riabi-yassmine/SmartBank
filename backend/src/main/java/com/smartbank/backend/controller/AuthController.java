package com.smartbank.backend.controller;

import com.smartbank.backend.dto.AuthResponse;
import com.smartbank.backend.dto.ChangePasswordRequest;
import com.smartbank.backend.dto.LoginRequest;
import com.smartbank.backend.dto.RegisterRequest;
import com.smartbank.backend.dto.UserDto;
import com.smartbank.backend.service.AuthService;
import com.smartbank.backend.service.EmailVerificationService;
import com.smartbank.backend.dto.ForgotPasswordRequest;
import com.smartbank.backend.dto.ResetPasswordRequest;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final EmailVerificationService emailVerificationService;

    public AuthController(
            AuthService authService,
            EmailVerificationService emailVerificationService) {

        this.authService = authService;
        this.emailVerificationService = emailVerificationService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto register(
            @Valid @RequestBody RegisterRequest request) {

        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest request) {

        return authService.login(request);
    }

    @GetMapping("/verify-email")
    public Map<String, String> verifyEmail(
            @RequestParam String token) {

        emailVerificationService.verifyToken(token);

        return Map.of(
                "message",
                "Votre adresse e-mail a été vérifiée avec succès."
        );
    }

    @GetMapping("/me")
    public UserDto me(Authentication authentication) {

        return authService.me(
                Long.valueOf(authentication.getName())
        );
    }

    @PutMapping("/password")
    public Map<String, String> changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request) {

        authService.changePassword(
                Long.valueOf(authentication.getName()),
                request
        );

        return Map.of(
                "message",
                "Mot de passe modifié avec succès."
        );
    }

    @PostMapping("/forgot-password")
    public Map<String, String> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {

        authService.requestPasswordReset(request);

        return Map.of(
                "message",
                "Si cette adresse e-mail correspond à un compte vérifié, vous recevrez un lien de réinitialisation."
        );
    }

    @PostMapping("/reset-password")
    public Map<String, String> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        authService.resetPassword(request);

        return Map.of(
                "message",
                "Votre mot de passe a été réinitialisé avec succès."
        );
    }

}
