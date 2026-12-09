package com.shop.management.service;

import com.shop.management.model.AppUser;
import com.shop.management.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<AppUser> findAll() {
        return appUserRepository.findAllByOrderByUsernameAsc();
    }

    @Transactional
    public AppUser createUser(String username, String rawPassword, String fullName, String role) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (rawPassword == null || rawPassword.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        String cleanUsername = username.trim().toLowerCase();
        if (appUserRepository.findByUsernameIgnoreCase(cleanUsername).isPresent()) {
            throw new IllegalArgumentException("Username '" + cleanUsername + "' already exists.");
        }
        String normalizedRole = "ADMIN".equalsIgnoreCase(role) ? "ADMIN" : "CASHIER";

        AppUser user = new AppUser();
        user.setUsername(cleanUsername);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setFullName(fullName.trim());
        user.setRole(normalizedRole);
        user.setEnabled(true);
        return appUserRepository.save(user);
    }

    @Transactional
    public void toggleEnabled(Long id, String currentUsername) {
        AppUser user = appUserRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        if (user.getUsername().equalsIgnoreCase(currentUsername)) {
            throw new IllegalStateException("You cannot disable your own active account.");
        }
        user.setEnabled(!user.isEnabled());
        appUserRepository.save(user);
    }

    @Transactional
    public void resetPassword(Long id, String newPassword) {
        if (newPassword == null || newPassword.length() < 4) {
            throw new IllegalArgumentException("New password must be at least 4 characters.");
        }
        AppUser user = appUserRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        user.setPassword(passwordEncoder.encode(newPassword));
        appUserRepository.save(user);
    }
}
