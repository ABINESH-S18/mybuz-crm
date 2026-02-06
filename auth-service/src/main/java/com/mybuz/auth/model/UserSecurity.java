package com.mybuz.auth.model;

import jakarta.persistence.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "user_security")
public class UserSecurity {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;
    
    // 2FA Settings
    @Column(name = "two_factor_enabled", nullable = false)
    private Boolean twoFactorEnabled = false;
    
    @Column(name = "two_factor_secret", length = 255)
    private String twoFactorSecret; // TOTP secret key
    
    @Column(name = "two_factor_method", length = 50)
    private String twoFactorMethod; // TOTP, SMS
    
    @Column(name = "backup_codes", columnDefinition = "TEXT")
    private String backupCodes; // JSON array of backup codes
    
    // OAuth2 Settings
    @Column(name = "oauth2_provider", length = 50)
    private String oauth2Provider; // Google, Microsoft, etc.
    
    @Column(name = "oauth2_provider_id", length = 255)
    private String oauth2ProviderId; // External provider user ID
    
    // Password Policy
    @Column(name = "password_changed_at")
    private LocalDateTime passwordChangedAt;
    
    @Column(name = "password_expires_at")
    private LocalDateTime passwordExpiresAt;
    
    @Column(name = "password_history", columnDefinition = "TEXT")
    private String passwordHistory; // JSON array of previous password hashes
    
    @Column(name = "failed_login_attempts", nullable = false)
    private Integer failedLoginAttempts = 0;
    
    @Column(name = "account_locked_until")
    private LocalDateTime accountLockedUntil;
    
    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;
    
    @Column(name = "last_login_ip", length = 45)
    private String lastLoginIp;
    
    // SAML Settings
    @Column(name = "saml_provider", length = 100)
    private String samlProvider;
    
    @Column(name = "saml_name_id", length = 255)
    private String samlNameId;
    
    // LDAP Settings
    @Column(name = "ldap_dn", length = 500)
    private String ldapDn; // LDAP Distinguished Name
    
    @Column(name = "ldap_synced", nullable = false)
    private Boolean ldapSynced = false;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public UUID getUserId() {
        return userId;
    }
    
    public void setUserId(UUID userId) {
        this.userId = userId;
    }
    
    public Boolean getTwoFactorEnabled() {
        return twoFactorEnabled;
    }
    
    public void setTwoFactorEnabled(Boolean twoFactorEnabled) {
        this.twoFactorEnabled = twoFactorEnabled;
    }
    
    public String getTwoFactorSecret() {
        return twoFactorSecret;
    }
    
    public void setTwoFactorSecret(String twoFactorSecret) {
        this.twoFactorSecret = twoFactorSecret;
    }
    
    public String getTwoFactorMethod() {
        return twoFactorMethod;
    }
    
    public void setTwoFactorMethod(String twoFactorMethod) {
        this.twoFactorMethod = twoFactorMethod;
    }
    
    public String getBackupCodes() {
        return backupCodes;
    }
    
    public void setBackupCodes(String backupCodes) {
        this.backupCodes = backupCodes;
    }
    
    public String getOauth2Provider() {
        return oauth2Provider;
    }
    
    public void setOauth2Provider(String oauth2Provider) {
        this.oauth2Provider = oauth2Provider;
    }
    
    public String getOauth2ProviderId() {
        return oauth2ProviderId;
    }
    
    public void setOauth2ProviderId(String oauth2ProviderId) {
        this.oauth2ProviderId = oauth2ProviderId;
    }
    
    public LocalDateTime getPasswordChangedAt() {
        return passwordChangedAt;
    }
    
    public void setPasswordChangedAt(LocalDateTime passwordChangedAt) {
        this.passwordChangedAt = passwordChangedAt;
    }
    
    public LocalDateTime getPasswordExpiresAt() {
        return passwordExpiresAt;
    }
    
    public void setPasswordExpiresAt(LocalDateTime passwordExpiresAt) {
        this.passwordExpiresAt = passwordExpiresAt;
    }
    
    public String getPasswordHistory() {
        return passwordHistory;
    }
    
    public void setPasswordHistory(String passwordHistory) {
        this.passwordHistory = passwordHistory;
    }
    
    public Integer getFailedLoginAttempts() {
        return failedLoginAttempts;
    }
    
    public void setFailedLoginAttempts(Integer failedLoginAttempts) {
        this.failedLoginAttempts = failedLoginAttempts;
    }
    
    public LocalDateTime getAccountLockedUntil() {
        return accountLockedUntil;
    }
    
    public void setAccountLockedUntil(LocalDateTime accountLockedUntil) {
        this.accountLockedUntil = accountLockedUntil;
    }
    
    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }
    
    public void setLastLoginAt(LocalDateTime lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }
    
    public String getLastLoginIp() {
        return lastLoginIp;
    }
    
    public void setLastLoginIp(String lastLoginIp) {
        this.lastLoginIp = lastLoginIp;
    }
    
    public String getSamlProvider() {
        return samlProvider;
    }
    
    public void setSamlProvider(String samlProvider) {
        this.samlProvider = samlProvider;
    }
    
    public String getSamlNameId() {
        return samlNameId;
    }
    
    public void setSamlNameId(String samlNameId) {
        this.samlNameId = samlNameId;
    }
    
    public String getLdapDn() {
        return ldapDn;
    }
    
    public void setLdapDn(String ldapDn) {
        this.ldapDn = ldapDn;
    }
    
    public Boolean getLdapSynced() {
        return ldapSynced;
    }
    
    public void setLdapSynced(Boolean ldapSynced) {
        this.ldapSynced = ldapSynced;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

