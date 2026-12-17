package com.gairola.authratelimiter.service;


import com.gairola.authratelimiter.dto.LoginRateStatus;
import com.gairola.authratelimiter.dto.LoginResponse;
import com.gairola.authratelimiter.exeception.LoginRateLimitException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    private final LoginRateLimitService rateLimitService;
    private final AuthenticationManager authenticationManager;

    public LoginService(
            LoginRateLimitService rateLimitService,
            AuthenticationManager authenticationManager) {

        this.rateLimitService = rateLimitService;
        this.authenticationManager = authenticationManager;
    }

    public LoginResponse login(
            String userId,
            String password,
            String ipAddress) {

        // 1. Check whether the user is currently blocked.
        LoginRateStatus status =
                rateLimitService.checkLogin(userId);

        if (status.isBlocked()) {
            throw new LoginRateLimitException(
                    status.getRetryAfter());
        }

        try {

            // 2. Authenticate against your existing user store.
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    userId,
                                    password
                            )
                    );

            // 3. Successful login: clear failed attempts.
            rateLimitService.loginSuccess(userId);

            // Generate your JWT/session here, if applicable.
            return new LoginResponse(
                    true,
                    "Login successful"
            );

        } catch (BadCredentialsException ex) {

            // 4. Incorrect password: record the failed attempt.
            LoginRateStatus failureStatus =
                    rateLimitService.recordFailure(
                            userId,
                            ipAddress
                    );

            if (failureStatus.isBlocked()) {
                throw new LoginRateLimitException(
                        failureStatus.getRetryAfter());
            }

            throw new BadCredentialsException(
                    "Invalid User ID or Password");
        }
    }
}