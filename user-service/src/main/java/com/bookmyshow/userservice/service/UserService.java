package com.bookmyshow.userservice.service;

import com.bookmyshow.userservice.dto.*;
import com.bookmyshow.userservice.entity.User;
import com.bookmyshow.userservice.repository.UserRepository;
import com.bookmyshow.userservice.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * UserService — business logic layer.
 *
 * LAYERED ARCHITECTURE (3-tier):
 *   Controller (HTTP) → Service (business logic) → Repository (data access)
 *
 *   WHY layers?
 *   SRP: Each layer has ONE job.
 *   - Controller: parse HTTP, validate input, return HTTP response
 *   - Service: business rules, orchestrate, @Transactional
 *   - Repository: talk to database only
 *
 *   This means you can test business logic WITHOUT HTTP or database.
 *
 * @Transactional:
 *   register() is wrapped in a transaction. If any line throws an exception,
 *   the ENTIRE operation is rolled back. Either the user is saved fully, or not at all.
 *   This is ATOMICITY — one of the ACID properties.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered: " + request.getEmail());
        }

        // Build User entity — password hashed with BCrypt before saving
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword())) // NEVER store plain text
                .phone(request.getPhone())
                .role(User.Role.USER) // default role for new registrations
                .build();

        User savedUser = userRepository.save(user);
        log.info("New user registered: {}", savedUser.getEmail());

        return UserResponse.from(savedUser);
    }

    public LoginResponse login(LoginRequest request) {
        // AuthenticationManager verifies email + password via DaoAuthenticationProvider
        // Under the hood: loads user via CustomUserDetailsService, compares BCrypt hashes
        // Throws AuthenticationException if credentials are wrong → Spring auto-returns 403
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtUtil.generateToken(user);
        log.info("User logged in: {}", user.getEmail());

        return new LoginResponse(token, UserResponse.from(user));
    }

    public UserResponse getProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse updateProfile(String email, RegisterRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));
        user.setName(request.getName());
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        return UserResponse.from(userRepository.save(user));
    }
}
