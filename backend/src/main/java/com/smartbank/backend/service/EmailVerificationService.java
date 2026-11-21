package com.smartbank.backend.service;

import com.smartbank.backend.entity.EmailVerificationToken;
import com.smartbank.backend.entity.User;
import com.smartbank.backend.exception.ApiException;
import com.smartbank.backend.repository.EmailVerificationTokenRepository;
import com.smartbank.backend.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class EmailVerificationService {

    private final EmailVerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    public EmailVerificationService(
            EmailVerificationTokenRepository tokenRepository,
            UserRepository userRepository) {
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
    }

    // Generate a secure token and save only its hash
    @Transactional
    public String generateToken(User user) {

        tokenRepository.deleteByUserId(user.getId());

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        EmailVerificationToken token = new EmailVerificationToken();
        token.setTokenHash(hashToken(rawToken));
        token.setUser(user);
        token.setCreatedAt(LocalDateTime.now());
        token.setExpiresAt(LocalDateTime.now().plusHours(24));

        tokenRepository.save(token);

        return rawToken;
    }

    // Verify the token and activate email verification
    @Transactional
    public void verifyToken(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Token de vérification manquant."
            );
        }

        String tokenHash = hashToken(rawToken);

        EmailVerificationToken token = tokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "Lien de vérification invalide."
                ));

        if (token.getUsedAt() != null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Ce lien de vérification a déjà été utilisé."
            );
        }

        if (!token.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Ce lien de vérification a expiré."
            );
        }

        User user = token.getUser();
        user.setEmailVerified(true);

        token.setUsedAt(LocalDateTime.now());

        userRepository.save(user);
        tokenRepository.save(token);
    }

    // SHA-256 hashing
    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );
            return HexFormat.of().formatHex(hash);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Impossible de sécuriser le token.", e
            );
        }
    }
}
