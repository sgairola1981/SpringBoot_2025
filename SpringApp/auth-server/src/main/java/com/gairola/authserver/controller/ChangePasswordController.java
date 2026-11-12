package com.gairola.authserver.controller;


import com.gairola.authserver.entity.AppUser;
import com.gairola.authserver.repository.AppUserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ChangePasswordController {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public ChangePasswordController(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder) {

        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Display Change Password Page
    @GetMapping("/change-password")
    public String showChangePasswordPage(
            Authentication authentication,
            Model model) {

        if (authentication == null ||
                !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        return "change-password";
    }

    // Update Password
    @PostMapping("/change-password")
    public String changePassword(
            Authentication authentication,

            @RequestParam("currentPassword")
            String currentPassword,

            @RequestParam("newPassword")
            String newPassword,

            @RequestParam("confirmPassword")
            String confirmPassword,

            RedirectAttributes redirectAttributes) {

        if (authentication == null ||
                !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        try {

            String username = authentication.getName();

            // Fetch logged-in user
            AppUser user = appUserRepository
                    .findByUsername(username)
                    .orElseThrow(() ->
                            new RuntimeException("User not found"));

            // Verify current password
            if (!passwordEncoder.matches(
                    currentPassword,
                    user.getPassword())) {

                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "Current password is incorrect.");

                return "redirect:/change-password";
            }

            // Validate new password
            if (newPassword == null ||
                    newPassword.length() < 8) {

                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "New password must contain at least 8 characters.");

                return "redirect:/change-password";
            }

            // Confirm password
            if (!newPassword.equals(confirmPassword)) {

                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "New password and confirm password do not match.");

                return "redirect:/change-password";
            }

            // Prevent same password
            if (passwordEncoder.matches(
                    newPassword,
                    user.getPassword())) {

                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "New password must be different from current password.");

                return "redirect:/change-password";
            }

            // Encode and update password
            user.setPassword(passwordEncoder.encode(newPassword));

            appUserRepository.save(user);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Password changed successfully.");

            return "redirect:/change-password";

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Unable to change password. Please try again.");

            return "redirect:/change-password";
        }
    }
}
