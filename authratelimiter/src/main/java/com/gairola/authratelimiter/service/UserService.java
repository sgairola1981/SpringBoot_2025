
package com.gairola.authratelimiter.service;

import com.gairola.authratelimiter.dto.CreateUserRequest;
import com.gairola.authratelimiter.entity.AppUser;
import com.gairola.authratelimiter.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public String createUser(CreateUserRequest request) {

        if (request.getUsername() == null ||
                request.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (request.getPassword() == null ||
                request.getPassword().length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters");
        }

        String username = request.getUsername().trim();

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "User ID already exists");
        }

        String role = request.getRole() == null
                ? "USER"
                : request.getRole().trim().toUpperCase();

        if (!role.equals("USER") && !role.equals("ADMIN")) {
            throw new IllegalArgumentException("Invalid role");
        }

        AppUser user = new AppUser();

        user.setUsername(username);
        user.setPassword(
                passwordEncoder.encode(request.getPassword()));
        user.setRole(role);
        user.setStatus("Active");

        userRepository.save(user);

        return "User created successfully";
    }
}
