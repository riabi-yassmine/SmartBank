package com.smartbank.backend.service;

import com.smartbank.backend.dto.AuthResponse;
import com.smartbank.backend.dto.LoginRequest;
import com.smartbank.backend.dto.RegisterRequest;
import com.smartbank.backend.dto.UserDto;
import com.smartbank.backend.dto.ChangePasswordRequest;
import com.smartbank.backend.entity.Role;
import com.smartbank.backend.entity.User;
import com.smartbank.backend.exception.ApiException;
import com.smartbank.backend.repository.UserRepository;
import com.smartbank.backend.security.JwtService;
import com.smartbank.backend.dto.ForgotPasswordRequest;
import com.smartbank.backend.dto.ResetPasswordRequest;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class AuthService {

    private static final String CGU_VERSION = "CGU-1.0";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailVerificationService emailVerificationService;
    private final EmailService emailService;
    private final PasswordResetService passwordResetService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            EmailVerificationService emailVerificationService,
            EmailService emailService,
            PasswordResetService passwordResetService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailVerificationService = emailVerificationService;
        this.emailService = emailService;
        this.passwordResetService = passwordResetService;
    }

    // US01 : créer un compte
    public UserDto register(RegisterRequest request) {

        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Cet e-mail est déjà utilisé."
            );
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);
        user.setActive(true);
        user.setEmailVerified(false);
        user.setCreatedAt(LocalDate.now());
        user.setCguVersion(CGU_VERSION);
        user.setCguAcceptedAt(LocalDate.now());

        User savedUser = userRepository.save(user);

        String token = emailVerificationService.generateToken(savedUser);

        emailService.sendVerificationEmail(savedUser.getEmail(), token);

        return UserDto.from(savedUser);
    }

    // US02 : se connecter
    public AuthResponse login(LoginRequest request) {

        User user = userRepository
                .findByEmailIgnoreCase(request.email().trim())
                .orElse(null);

        if (user == null ||
                !passwordEncoder.matches(
                        request.password(),
                        user.getPasswordHash())) {

            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "E-mail ou mot de passe incorrect."
            );
        }

        if (!user.isEmailVerified()) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "Veuillez vérifier votre adresse e-mail avant de vous connecter."
            );
        }

        if (!user.isActive()) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "Ce compte est désactivé. Contactez l'administrateur."
            );
        }

        return new AuthResponse(
                jwtService.generate(user),
                UserDto.from(user)
        );
    }

    public UserDto me(Long userId) {
        return userRepository.findById(userId)
                .map(UserDto::from)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "Utilisateur introuvable."
                ));
    }

    // US34 : changer le mot de passe
    @Transactional
    public void changePassword(
            Long userId,
            ChangePasswordRequest request) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "Utilisateur introuvable."
                ));

        if (!passwordEncoder.matches(
                request.currentPassword(),
                user.getPasswordHash())) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Le mot de passe actuel est incorrect."
            );
        }

        if (request.currentPassword().equals(request.newPassword())) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Le nouveau mot de passe doit être différent de l'ancien."
            );
        }

        user.setPasswordHash(
                passwordEncoder.encode(request.newPassword())
        );
    }


    public void requestPasswordReset(ForgotPasswordRequest request) {

        userRepository.findByEmailIgnoreCase(request.email().trim())
                .ifPresent(user -> {
                    if (user.isEmailVerified() && user.isActive()) {
                        String token = passwordResetService.generateToken(user);

                        emailService.sendPasswordResetEmail(
                                user.getEmail(),
                                token
                        );
                    }
                });
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {

        User user = passwordResetService.validateToken(request.token());

        user.setPasswordHash(
                passwordEncoder.encode(request.newPassword())
        );

        userRepository.save(user);

        passwordResetService.markTokenAsUsed(request.token());
    }

}
