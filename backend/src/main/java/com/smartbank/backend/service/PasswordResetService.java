package com.smartbank.backend.service;

import com.smartbank.backend.entity.PasswordResetToken;
import com.smartbank.backend.entity.User;
import com.smartbank.backend.exception.ApiException;
import com.smartbank.backend.repository.PasswordResetTokenRepository;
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
public class PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordResetService(
            PasswordResetTokenRepository tokenRepository,
            UserRepository userRepository) {

        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public String generateToken(User user) {

        tokenRepository.deleteByUserId(user.getId());

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        PasswordResetToken token = new PasswordResetToken();

        token.setTokenHash(hashToken(rawToken));
        token.setUser(user);
        token.setCreatedAt(LocalDateTime.now());
        token.setExpiresAt(LocalDateTime.now().plusMinutes(30));

        tokenRepository.save(token);

        return rawToken;
    }

    @Transactional
    public User validateToken(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Token de réinitialisation manquant."
            );
        }

        PasswordResetToken token = tokenRepository
                .findByTokenHash(hashToken(rawToken))
                .orElseThrow(() -> new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "Lien de réinitialisation invalide."
                ));

        if (token.getUsedAt() != null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Ce lien a déjà été utilisé."
            );
        }

        if (!token.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Ce lien de réinitialisation a expiré."
            );
        }

        return token.getUser();
    }

    @Transactional
    public void markTokenAsUsed(String rawToken) {

        PasswordResetToken token = tokenRepository
                .findByTokenHash(hashToken(rawToken))
                .orElseThrow(() -> new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "Lien de réinitialisation invalide."
                ));

        token.setUsedAt(LocalDateTime.now());

        tokenRepository.save(token);
    }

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
