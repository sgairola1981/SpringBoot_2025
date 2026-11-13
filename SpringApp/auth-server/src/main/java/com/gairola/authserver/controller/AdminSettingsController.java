
package com.gairola.authserver.controller;

import com.gairola.authserver.entity.AppSettings;
import com.gairola.authserver.service.AppSettingsService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/settings")
public class AdminSettingsController {

    private final AppSettingsService appSettingsService;

    public AdminSettingsController(
            AppSettingsService appSettingsService) {
        this.appSettingsService = appSettingsService;
    }

    /**
     * Display Admin Settings page.
     */
    @GetMapping
    public String settings(Model model) {

        AppSettings settings = appSettingsService.getSettings();

        model.addAttribute("settings", settings);
        model.addAttribute("role", "ADMIN");

        return "admin-settings";
    }

    /**
     * Save Admin Settings.
     */
    @PostMapping("/save")
    public String saveSettings(
            @ModelAttribute("settings") AppSettings form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        // Validate application settings
        if (form.getApplicationName() == null ||
                form.getApplicationName().isBlank()) {

            bindingResult.rejectValue(
                    "applicationName",
                    "applicationName.required",
                    "Application name is required."
            );
        }

        if (form.getMinPasswordLength() == null ||
                form.getMinPasswordLength() < 6 ||
                form.getMinPasswordLength() > 30) {

            bindingResult.rejectValue(
                    "minPasswordLength",
                    "minPasswordLength.invalid",
                    "Password length must be between 6 and 30."
            );
        }

        if (form.getMaxLoginAttempts() == null ||
                form.getMaxLoginAttempts() < 1 ||
                form.getMaxLoginAttempts() > 20) {

            bindingResult.rejectValue(
                    "maxLoginAttempts",
                    "maxLoginAttempts.invalid",
                    "Login attempts must be between 1 and 20."
            );
        }

        if (form.getSessionTimeout() == null ||
                form.getSessionTimeout() < 1 ||
                form.getSessionTimeout() > 1440) {

            bindingResult.rejectValue(
                    "sessionTimeout",
                    "sessionTimeout.invalid",
                    "Session timeout must be between 1 and 1440 minutes."
            );
        }

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please check the settings and correct invalid values."
            );

            return "redirect:/admin/settings";
        }

        try {

            appSettingsService.saveSettings(form);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Application settings saved successfully."
            );

        } catch (Exception e) {

            // Log the actual exception on the server.
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Unable to save application settings. Please try again."
            );

        }

        return "redirect:/admin/settings";
    }
}
