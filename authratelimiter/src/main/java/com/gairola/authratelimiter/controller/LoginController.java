package com.gairola.authratelimiter.controller;

import com.gairola.authratelimiter.dto.LoginRequest;
import com.gairola.authratelimiter.dto.LoginResponse;
import com.gairola.authratelimiter.service.LoginService;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class LoginController {

    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    @PostMapping("/login")
    public LoginResponse login(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {

        String ipAddress = httpRequest.getRemoteAddr();

        return loginService.login(
                request.getUserId(),
                request.getPassword(),
                ipAddress
        );
    }
}