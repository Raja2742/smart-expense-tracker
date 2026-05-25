package com.expensetracker.backend.service;

import com.expensetracker.backend.exception.EmailAlreadyExistsException;
import com.expensetracker.backend.dto.RegisterRequest;
import com.expensetracker.backend.entity.User;
import com.expensetracker.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.expensetracker.backend.security.JwtService;

import com.expensetracker.backend.dto.LoginRequest;
import com.expensetracker.backend.exception.InvalidCredentialsException;

import java.util.Optional;


@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    public void register(RegisterRequest request) {

        // Step 1 - Check existing email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        // Step 2 - Create entity
        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());

        // Step 3 - Hash password
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Step 4 - Save user
        userRepository.save(user);
    }

    public String login(LoginRequest request) {

        // Step 1 - Find user by email
        Optional<User> optionalUser =
                userRepository.findByEmail(request.getEmail());

        // Step 2 - Check user exists
        if (optionalUser.isEmpty()) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        User user = optionalUser.get();

        // Step 3 - Verify password
        boolean matches = passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        );

        if (!matches) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        // Step 4 - Success
        return jwtService.generateToken(user.getEmail());
    }
}