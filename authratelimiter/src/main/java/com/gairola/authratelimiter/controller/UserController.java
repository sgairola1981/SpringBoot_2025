
package com.gairola.authratelimiter.controller;

import com.gairola.authratelimiter.dto.CreateUserRequest;
import com.gairola.authratelimiter.service.UserService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createUser(
            @RequestBody CreateUserRequest request) {
        System.out.println(
                new BCryptPasswordEncoder().encode("admin")
        );
        String message = userService.createUser(request);

        return ResponseEntity.ok(message);
    }
}
