package com.careerpilot.service;

import com.careerpilot.exception.InvalidCredentialsException;
import com.careerpilot.model.dto.AuthResponse;
import com.careerpilot.model.dto.LoginRequest;
import com.careerpilot.model.dto.RegisterRequest;
import com.careerpilot.model.entity.User;
import com.careerpilot.repository.UserRepository;
import com.careerpilot.util.PasswordUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }

        // Hash password
        String hashedPassword = PasswordUtil.hashPassword(request.getPassword());

        // Create user
        User user = new User(request.getName(), request.getEmail(), hashedPassword, User.UserRole.USER);
        user = userRepository.save(user);

        // Return response
        return new AuthResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                "User registered successfully");
    }

    public AuthResponse login(LoginRequest request) {
        // Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        // Verify password
        if (!PasswordUtil.verifyPassword(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        // Return response
        return new AuthResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                "Login successful");
    }

    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));
    }
}
