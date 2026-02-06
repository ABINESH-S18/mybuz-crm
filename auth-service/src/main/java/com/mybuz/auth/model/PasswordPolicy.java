package com.mybuz.auth.model;

import jakarta.persistence.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "password_policies")
public class PasswordPolicy {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @Column(name = "policy_name", nullable = false, length = 255)
    private String policyName;
    
    @Column(name = "min_length", nullable = false)
    private Integer minLength = 8;
    
    @Column(name = "require_uppercase", nullable = false)
    private Boolean requireUppercase = true;
    
    @Column(name = "require_lowercase", nullable = false)
    private Boolean requireLowercase = true;
    
    @Column(name = "require_numbers", nullable = false)
    private Boolean requireNumbers = true;
    
    @Column(name = "require_special_chars", nullable = false)
    private Boolean requireSpecialChars = true;
    
    @Column(name = "password_expiry_days")
    private Integer passwordExpiryDays; // null = no expiration
    
    @Column(name = "password_history_count")
    private Integer passwordHistoryCount = 5; // Remember last N passwords
    
    @Column(name = "max_login_attempts", nullable = false)
    private Integer maxLoginAttempts = 5;
    
    @Column(name = "lockout_duration_minutes", nullable = false)
    private Integer lockoutDurationMinutes = 30;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "is_default", nullable = false)
    private Boolean isDefault = false;
    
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
    
    public String getPolicyName() {
        return policyName;
    }
    
    public void setPolicyName(String policyName) {
        this.policyName = policyName;
    }
    
    public Integer getMinLength() {
        return minLength;
    }
    
    public void setMinLength(Integer minLength) {
        this.minLength = minLength;
    }
    
    public Boolean getRequireUppercase() {
        return requireUppercase;
    }
    
    public void setRequireUppercase(Boolean requireUppercase) {
        this.requireUppercase = requireUppercase;
    }
    
    public Boolean getRequireLowercase() {
        return requireLowercase;
    }
    
    public void setRequireLowercase(Boolean requireLowercase) {
        this.requireLowercase = requireLowercase;
    }
    
    public Boolean getRequireNumbers() {
        return requireNumbers;
    }
    
    public void setRequireNumbers(Boolean requireNumbers) {
        this.requireNumbers = requireNumbers;
    }
    
    public Boolean getRequireSpecialChars() {
        return requireSpecialChars;
    }
    
    public void setRequireSpecialChars(Boolean requireSpecialChars) {
        this.requireSpecialChars = requireSpecialChars;
    }
    
    public Integer getPasswordExpiryDays() {
        return passwordExpiryDays;
    }
    
    public void setPasswordExpiryDays(Integer passwordExpiryDays) {
        this.passwordExpiryDays = passwordExpiryDays;
    }
    
    public Integer getPasswordHistoryCount() {
        return passwordHistoryCount;
    }
    
    public void setPasswordHistoryCount(Integer passwordHistoryCount) {
        this.passwordHistoryCount = passwordHistoryCount;
    }
    
    public Integer getMaxLoginAttempts() {
        return maxLoginAttempts;
    }
    
    public void setMaxLoginAttempts(Integer maxLoginAttempts) {
        this.maxLoginAttempts = maxLoginAttempts;
    }
    
    public Integer getLockoutDurationMinutes() {
        return lockoutDurationMinutes;
    }
    
    public void setLockoutDurationMinutes(Integer lockoutDurationMinutes) {
        this.lockoutDurationMinutes = lockoutDurationMinutes;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public Boolean getIsDefault() {
        return isDefault;
    }
    
    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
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

