
package com.gairola.authserver.controller;

import com.gairola.authserver.entity.AppUser;
import com.gairola.authserver.repository.AppUserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProfileController {

    private final AppUserRepository appUserRepository;

    public ProfileController(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {

        // Check authentication
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        // Get logged-in username
        String username = authentication.getName();

        // Fetch user from Oracle database
        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found: " + username));

        // Send user details to Thymeleaf
        model.addAttribute("user", user);

        return "profile";
    }
}
