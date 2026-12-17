
package com.gairola.authserver.controller;

import com.gairola.authserver.dto.LoginRequest;
import com.gairola.authserver.dto.LoginResponse;
import com.gairola.authserver.dto.LoginRateStatus;
import com.gairola.authserver.entity.AppUser;
import com.gairola.authserver.repository.AppUserRepository;
import com.gairola.authserver.service.JwtService;
import com.gairola.authserver.service.LoginRateLimitService;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository repository;
    private final JwtService jwtService;
    private final LoginRateLimitService rateLimitService;

    public AuthController(
            AuthenticationManager authenticationManager,
            AppUserRepository repository,
            JwtService jwtService,
            LoginRateLimitService rateLimitService) {

        this.authenticationManager = authenticationManager;
        this.repository = repository;
        this.jwtService = jwtService;
        this.rateLimitService = rateLimitService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {

        String username = request.getUsername();

        if (username == null || username.trim().isEmpty()
                || request.getPassword() == null
                || request.getPassword().isEmpty()) {

            return ResponseEntity.badRequest()
                    .body("Username and password are required");
        }

        String ipAddress = httpRequest.getRemoteAddr();

        // 1. Check Oracle rate limiter
        LoginRateStatus status =
                rateLimitService.checkLogin(username);

        if (status.isBlocked()) {
            return ResponseEntity
                    .status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Too many login attempts. Retry after "
                            + status.getRetryAfter() + " seconds.");
        }

        try {

            // 2. Authenticate username and password
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            username,
                            request.getPassword()
                    )
            );

            // 3. Reset failed attempts in Oracle
            rateLimitService.loginSuccess(username);

            // 4. Fetch authenticated user
            AppUser user = repository.findByUsername(username)
                    .orElseThrow();

            // 5. Generate JWT
            String token = jwtService.generateToken(
                    user.getUsername(),
                    user.getRole()
            );

            // 6. Return JWT
            return ResponseEntity.ok(
                    new LoginResponse(
                            token,
                            user.getUsername(),
                            user.getRole()
                    )
            );

        } catch (AuthenticationException ex) {

            // 7. Record failed attempt in Oracle
            LoginRateStatus failureStatus =
                    rateLimitService.recordFailure(
                            username,
                            ipAddress
                    );

            if (failureStatus.isBlocked()) {
                return ResponseEntity
                        .status(HttpStatus.TOO_MANY_REQUESTS)
                        .body("Account temporarily blocked. Retry after "
                                + failureStatus.getRetryAfter()
                                + " seconds.");
            }

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid username or password");
        }
    }
}
