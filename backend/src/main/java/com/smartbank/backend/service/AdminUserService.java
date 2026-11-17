package com.smartbank.backend.service;

import com.smartbank.backend.dto.UserDto;
import com.smartbank.backend.entity.Role;
import com.smartbank.backend.entity.User;
import com.smartbank.backend.exception.ApiException;
import com.smartbank.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class AdminUserService {

    private final UserRepository userRepository;

    public AdminUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // US30 : liste + recherche par nom ou e-mail
    @Transactional(readOnly = true)
    public List<UserDto> list(String search) {
        String q = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        return userRepository.search(q).stream().map(UserDto::from).toList();
    }

    // US31 : activer ou désactiver un compte
    @Transactional
    public UserDto setActive(Long userId, boolean active) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Utilisateur introuvable."));

        if (!active && user.getRole() == Role.ADMIN) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Un compte administrateur ne peut pas être désactivé.");
        }

        user.setActive(active); // enregistré automatiquement à la fin de la transaction
        return UserDto.from(user);
    }
}