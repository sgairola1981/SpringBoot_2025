package com.gairola.authserver.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "APP_SETTINGS")
@SequenceGenerator(
        name = "app_settings_generator",
        sequenceName = "APP_SETTINGS_SEQ",
        allocationSize = 1
)
public class AppSettings {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "app_settings_generator"
    )
    @Column(name = "ID")
    private Long id;

    // General Settings
    @Column(name = "APPLICATION_NAME", length = 150)
    private String applicationName;

    @Column(name = "APPLICATION_VERSION", length = 30)
    private String applicationVersion;

    @Column(name = "ORGANIZATION_NAME", length = 200)
    private String organizationName;

    @Column(name = "SUPPORT_EMAIL", length = 150)
    private String supportEmail;

    @Column(name = "LANGUAGE", length = 20)
    private String language;

    @Column(name = "TIME_ZONE", length = 60)
    private String timeZone;

    // User Management Settings
    @Column(name = "ALLOW_REGISTRATION")
    private Boolean allowRegistration;

    @Column(name = "REQUIRE_APPROVAL")
    private Boolean requireApproval;

    @Column(name = "ALLOW_PROFILE_UPDATE")
    private Boolean allowProfileUpdate;

    @Column(name = "ALLOW_DEACTIVATION")
    private Boolean allowDeactivation;

    // Security Settings
    @Column(name = "MIN_PASSWORD_LENGTH")
    private Integer minPasswordLength;

    @Column(name = "MAX_LOGIN_ATTEMPTS")
    private Integer maxLoginAttempts;

    @Column(name = "SESSION_TIMEOUT")
    private Integer sessionTimeout;

    @Column(name = "PASSWORD_EXPIRY", length = 20)
    private String passwordExpiry;

    @Column(name = "REQUIRE_UPPERCASE")
    private Boolean requireUppercase;

    @Column(name = "REQUIRE_NUMBERS")
    private Boolean requireNumbers;

    @Column(name = "REQUIRE_SPECIAL_CHARACTERS")
    private Boolean requireSpecialCharacters;

    // Login Settings
    @Column(name = "REMEMBER_ME")
    private Boolean rememberMe;

    @Column(name = "SHOW_LOGIN_ERRORS")
    private Boolean showLoginErrors;

    @Column(name = "LOGIN_AUDIT")
    private Boolean loginAudit;

    // Audit Fields
    @Column(name = "CREATED_DATE")
    private LocalDateTime createdDate;

    @Column(name = "UPDATED_DATE")
    private LocalDateTime updatedDate;

    @PrePersist
    protected void onCreate() {
        if (createdDate == null) {
            createdDate = LocalDateTime.now();
        }
        updatedDate = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedDate = LocalDateTime.now();
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getApplicationName() {
        return applicationName;
    }

    public void setApplicationName(String applicationName) {
        this.applicationName = applicationName;
    }

    public String getApplicationVersion() {
        return applicationVersion;
    }

    public void setApplicationVersion(String applicationVersion) {
        this.applicationVersion = applicationVersion;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getSupportEmail() {
        return supportEmail;
    }

    public void setSupportEmail(String supportEmail) {
        this.supportEmail = supportEmail;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getTimeZone() {
        return timeZone;
    }

    public void setTimeZone(String timeZone) {
        this.timeZone = timeZone;
    }

    public Boolean getAllowRegistration() {
        return allowRegistration;
    }

    public void setAllowRegistration(Boolean allowRegistration) {
        this.allowRegistration = allowRegistration;
    }

    public Boolean getRequireApproval() {
        return requireApproval;
    }

    public void setRequireApproval(Boolean requireApproval) {
        this.requireApproval = requireApproval;
    }

    public Boolean getAllowProfileUpdate() {
        return allowProfileUpdate;
    }

    public void setAllowProfileUpdate(Boolean allowProfileUpdate) {
        this.allowProfileUpdate = allowProfileUpdate;
    }

    public Boolean getAllowDeactivation() {
        return allowDeactivation;
    }

    public void setAllowDeactivation(Boolean allowDeactivation) {
        this.allowDeactivation = allowDeactivation;
    }

    public Integer getMinPasswordLength() {
        return minPasswordLength;
    }

    public void setMinPasswordLength(Integer minPasswordLength) {
        this.minPasswordLength = minPasswordLength;
    }

    public Integer getMaxLoginAttempts() {
        return maxLoginAttempts;
    }

    public void setMaxLoginAttempts(Integer maxLoginAttempts) {
        this.maxLoginAttempts = maxLoginAttempts;
    }

    public Integer getSessionTimeout() {
        return sessionTimeout;
    }

    public void setSessionTimeout(Integer sessionTimeout) {
        this.sessionTimeout = sessionTimeout;
    }

    public String getPasswordExpiry() {
        return passwordExpiry;
    }

    public void setPasswordExpiry(String passwordExpiry) {
        this.passwordExpiry = passwordExpiry;
    }

    public Boolean getRequireUppercase() {
        return requireUppercase;
    }

    public void setRequireUppercase(Boolean requireUppercase) {
        this.requireUppercase = requireUppercase;
    }

    public Boolean getRequireNumbers() {
        return requireNumbers;
    }

    public void setRequireNumbers(Boolean requireNumbers) {
        this.requireNumbers = requireNumbers;
    }

    public Boolean getRequireSpecialCharacters() {
        return requireSpecialCharacters;
    }

    public void setRequireSpecialCharacters(Boolean requireSpecialCharacters) {
        this.requireSpecialCharacters = requireSpecialCharacters;
    }

    public Boolean getRememberMe() {
        return rememberMe;
    }

    public void setRememberMe(Boolean rememberMe) {
        this.rememberMe = rememberMe;
    }

    public Boolean getShowLoginErrors() {
        return showLoginErrors;
    }

    public void setShowLoginErrors(Boolean showLoginErrors) {
        this.showLoginErrors = showLoginErrors;
    }

    public Boolean getLoginAudit() {
        return loginAudit;
    }

    public void setLoginAudit(Boolean loginAudit) {
        this.loginAudit = loginAudit;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public LocalDateTime getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(LocalDateTime updatedDate) {
        this.updatedDate = updatedDate;
    }
}
