package com.swiftbill.pos.service;

import com.swiftbill.pos.dto.LoginRequest;
import com.swiftbill.pos.dto.LoginResponse;
import com.swiftbill.pos.dto.ProfileUpdateRequest;
import com.swiftbill.pos.exception.AppException;
import com.swiftbill.pos.model.User;
import com.swiftbill.pos.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsernameAndActiveTrue(request.getUsername())
                .orElseThrow(() -> AppException.badRequest("Invalid username or password"));

        // Simple plaintext comparison (replace with BCrypt in production)
        if (!user.getPassword().equals(request.getPassword())) {
            throw AppException.badRequest("Invalid username or password");
        }

        return toResponse(user, "Login successful");
    }

    @Transactional(readOnly = true)
    public LoginResponse getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .filter(u -> Boolean.TRUE.equals(u.getActive()))
                .orElseThrow(() -> AppException.notFound("User profile not found"));
        return toResponse(user, "Profile loaded");
    }

    @Transactional
    public LoginResponse updateProfile(Long userId, ProfileUpdateRequest request) {
        User user = userRepository.findById(userId)
                .filter(u -> Boolean.TRUE.equals(u.getActive()))
                .orElseThrow(() -> AppException.notFound("User not found"));

        String cleanName = request.getDisplayName() != null ? request.getDisplayName().trim() : "";
        if (cleanName.length() < 2) {
            throw AppException.badRequest("Name must be at least 2 characters.");
        }
        user.setDisplayName(cleanName);

        if (request.getNewPassword() != null && !request.getNewPassword().isBlank()) {
            String newPwd = request.getNewPassword().trim();
            if (newPwd.length() < 4) {
                throw AppException.badRequest("New password must be at least 4 characters.");
            }
            if (request.getCurrentPassword() == null || !user.getPassword().equals(request.getCurrentPassword())) {
                throw AppException.badRequest("Current password is incorrect.");
            }
            user.setPassword(newPwd);
        }

        user = userRepository.save(user);
        return toResponse(user, "Profile updated successfully");
    }

    private LoginResponse toResponse(User user, String message) {
        return LoginResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .displayName(user.getDisplayName())
                .role(user.getRole().name())
                .success(true)
                .message(message)
                .build();
    }
}
