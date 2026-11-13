package com.gairola.authserver.service;

import com.gairola.authserver.entity.AppSettings;
import com.gairola.authserver.repository.AppSettingsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppSettingsService {

    private final AppSettingsRepository appSettingsRepository;

    public AppSettingsService(AppSettingsRepository appSettingsRepository) {
        this.appSettingsRepository = appSettingsRepository;
    }

    /**
     * Returns the existing settings.
     * Creates default settings if no record exists.
     */
    @Transactional
    public AppSettings getSettings() {

        return appSettingsRepository.findFirstByOrderByIdAsc()
                .orElseGet(this::createDefaultSettings);
    }

    /**
     * Saves changes to the existing settings record.
     */
    @Transactional
    public AppSettings saveSettings(AppSettings form) {

        AppSettings settings = appSettingsRepository
                .findFirstByOrderByIdAsc()
                .orElseGet(this::createDefaultSettings);

        // General settings
        settings.setApplicationName(form.getApplicationName());
        settings.setApplicationVersion(form.getApplicationVersion());
        settings.setOrganizationName(form.getOrganizationName());
        settings.setSupportEmail(form.getSupportEmail());
        settings.setLanguage(form.getLanguage());
        settings.setTimeZone(form.getTimeZone());

        // User management settings
        settings.setAllowRegistration(
                Boolean.TRUE.equals(form.getAllowRegistration()));
        settings.setRequireApproval(
                Boolean.TRUE.equals(form.getRequireApproval()));
        settings.setAllowProfileUpdate(
                Boolean.TRUE.equals(form.getAllowProfileUpdate()));
        settings.setAllowDeactivation(
                Boolean.TRUE.equals(form.getAllowDeactivation()));

        // Security settings
        settings.setMinPasswordLength(form.getMinPasswordLength());
        settings.setMaxLoginAttempts(form.getMaxLoginAttempts());
        settings.setSessionTimeout(form.getSessionTimeout());
        settings.setPasswordExpiry(form.getPasswordExpiry());

        settings.setRequireUppercase(
                Boolean.TRUE.equals(form.getRequireUppercase()));
        settings.setRequireNumbers(
                Boolean.TRUE.equals(form.getRequireNumbers()));
        settings.setRequireSpecialCharacters(
                Boolean.TRUE.equals(form.getRequireSpecialCharacters()));

        // Login settings
        settings.setRememberMe(
                Boolean.TRUE.equals(form.getRememberMe()));
        settings.setShowLoginErrors(
                Boolean.TRUE.equals(form.getShowLoginErrors()));
        settings.setLoginAudit(
                Boolean.TRUE.equals(form.getLoginAudit()));

        return appSettingsRepository.save(settings);
    }

    /**
     * Creates the initial application settings.
     */
    private AppSettings createDefaultSettings() {

        AppSettings settings = new AppSettings();

        // General settings
        settings.setApplicationName("WFMS Portal");
        settings.setApplicationVersion("1.0.0");
        settings.setOrganizationName("WFMS");
        settings.setSupportEmail("support@example.com");
        settings.setLanguage("en");
        settings.setTimeZone("Asia/Kolkata");

        // User management settings
        settings.setAllowRegistration(true);
        settings.setRequireApproval(true);
        settings.setAllowProfileUpdate(true);
        settings.setAllowDeactivation(true);

        // Security settings
        settings.setMinPasswordLength(8);
        settings.setMaxLoginAttempts(5);
        settings.setSessionTimeout(30);
        settings.setPasswordExpiry("90");

        settings.setRequireUppercase(true);
        settings.setRequireNumbers(true);
        settings.setRequireSpecialCharacters(true);

        // Login settings
        settings.setRememberMe(false);
        settings.setShowLoginErrors(false);
        settings.setLoginAudit(true);

        return appSettingsRepository.save(settings);
    }
}