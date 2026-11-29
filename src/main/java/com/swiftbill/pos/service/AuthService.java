package com.swiftbill.pos.service;

import com.swiftbill.pos.dto.LoginRequest;
import com.swiftbill.pos.dto.LoginResponse;
import com.swiftbill.pos.exception.AppException;
import com.swiftbill.pos.model.User;
import com.swiftbill.pos.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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

        return LoginResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .displayName(user.getDisplayName())
                .role(user.getRole().name())
                .success(true)
                .message("Login successful")
                .build();
    }
}
