
package com.gairola.dashboard.controller;

import com.gairola.dashboard.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import java.util.Map;

@Controller
public class DashboardController {

    private final AuthService authService;

    public DashboardController(AuthService authService) {
        this.authService = authService;
    }

    // =========================================
    // HOME
    // =========================================

    @GetMapping("/")
    public String home(HttpSession session) {

        if (isAuthenticated(session)) {
            return "redirect:/welcome";
        }

        return "redirect:/login";
    }

    // =========================================
    // LOGIN PAGE
    // =========================================

    @GetMapping("/login")
    public String loginPage(HttpSession session) {

        if (isAuthenticated(session)) {
            return "redirect:/welcome";
        }

        return "login";
    }

    // =========================================
    // LOGIN PROCESS
    // =========================================

    @PostMapping("/login")
    public String login(
            @RequestParam String username,
            @RequestParam String password,
            HttpServletRequest request,
            HttpSession session,
            Model model) {

        try {

            // Authenticate through Auth Server
            Map<String, Object> response =
                    authService.login(username, password);

            String token =
                    (String) response.get("token");

            String loggedUsername =
                    (String) response.get("username");

            String role =
                    (String) response.get("role");

            // Validate Auth Server response
            if (token == null || token.isBlank()
                    || loggedUsername == null
                    || loggedUsername.isBlank()) {

                model.addAttribute(
                        "error",
                        "Invalid response from authentication server"
                );

                return "login";
            }

            // Change session ID after successful login
            request.changeSessionId();

            // Store JWT
            session.setAttribute("JWT_TOKEN", token);

            // Store username
            session.setAttribute("USERNAME", loggedUsername);

            // Store role
            session.setAttribute("ROLE", role);

            // Session timeout: 30 minutes
            session.setMaxInactiveInterval(30 * 60);

            return "redirect:/dashboard";

        } catch (Exception e) {

            model.addAttribute(
                    "error",
                    "Invalid username or password"
            );

            return "login";
        }
    }

    // =========================================
    // DASHBOARD
    // =========================================

    @GetMapping("/dashboard")
    public String dashboard(
            HttpSession session,
            Model model) {

        if (!isAuthenticated(session)) {
            return "redirect:/login";
        }

        model.addAttribute(
                "username",
                session.getAttribute("USERNAME")
        );

        model.addAttribute(
                "role",
                session.getAttribute("ROLE")
        );

        return "welcome";
    }

    // =========================================
    // LOGOUT
    // =========================================

    @PostMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "redirect:/login?logout=true";
    }

    // =========================================
    // SESSION VALIDATION
    // =========================================

    private boolean isAuthenticated(HttpSession session) {

        return session.getAttribute("JWT_TOKEN") != null
                && session.getAttribute("USERNAME") != null;
    }
    @GetMapping("/reports")
    public String reports(HttpSession session, Model model) {

        String username = (String) session.getAttribute("USERNAME");

        if (username == null) {
            return "redirect:/login";
        }

        String role = (String) session.getAttribute("ROLE");

        model.addAttribute("username", username);
        model.addAttribute("role", role);

        // Sample report data
        List<Map<String, String>> reports = new ArrayList<>();

        reports.add(Map.of(
                "id", "RPT001",
                "name", "User Activity Report",
                "category", "User",
                "reportDate", "2026-11-12",
                "status", "Completed"
        ));

        reports.add(Map.of(
                "id", "RPT002",
                "name", "Login History Report",
                "category", "Security",
                "reportDate", "2026-11-11",
                "status", "Completed"
        ));

        reports.add(Map.of(
                "id", "RPT003",
                "name", "Monthly Summary",
                "category", "Financial",
                "reportDate", "2026-11-10",
                "status", "Pending"
        ));

        reports.add(Map.of(
                "id", "RPT004",
                "name", "User Registration Report",
                "category", "User",
                "reportDate", "2026-11-09",
                "status", "Failed"
        ));

        model.addAttribute("reports", reports);
        model.addAttribute("totalReports", reports.size());

        model.addAttribute("completedReports",
                reports.stream()
                        .filter(r -> "Completed".equals(r.get("status")))
                        .count());

        model.addAttribute("pendingReports",
                reports.stream()
                        .filter(r -> "Pending".equals(r.get("status")))
                        .count());

        model.addAttribute("failedReports",
                reports.stream()
                        .filter(r -> "Failed".equals(r.get("status")))
                        .count());

        return "reports";
    }
}
