package com.mybuz.i18n.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "languages", indexes = {
    @Index(name = "idx_languages_code", columnList = "code", unique = true),
    @Index(name = "idx_languages_active", columnList = "is_active")
})
public class Language {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Column(name = "code", unique = true, nullable = false, length = 10)
    private String code; // ISO 639-1 code (e.g., "en", "fr", "es")
    
    @NotBlank
    @Column(name = "name", nullable = false, length = 100)
    private String name; // Display name (e.g., "English", "French")
    
    @Column(name = "native_name", length = 100)
    private String nativeName; // Native name (e.g., "English", "Français")
    
    @Column(name = "flag_icon", length = 50)
    private String flagIcon; // Flag icon class or emoji
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "is_default", nullable = false)
    private Boolean isDefault = false;
    
    @Column(name = "is_rtl", nullable = false)
    private Boolean isRtl = false; // Right-to-left language
    
    @Column(name = "date_format", length = 50)
    private String dateFormat = "yyyy-MM-dd";
    
    @Column(name = "time_format", length = 50)
    private String timeFormat = "HH:mm:ss";
    
    @Column(name = "currency_code", length = 10)
    private String currencyCode; // ISO 4217 currency code
    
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
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getNativeName() {
        return nativeName;
    }
    
    public void setNativeName(String nativeName) {
        this.nativeName = nativeName;
    }
    
    public String getFlagIcon() {
        return flagIcon;
    }
    
    public void setFlagIcon(String flagIcon) {
        this.flagIcon = flagIcon;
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
    
    public Boolean getIsRtl() {
        return isRtl;
    }
    
    public void setIsRtl(Boolean isRtl) {
        this.isRtl = isRtl;
    }
    
    public String getDateFormat() {
        return dateFormat;
    }
    
    public void setDateFormat(String dateFormat) {
        this.dateFormat = dateFormat;
    }
    
    public String getTimeFormat() {
        return timeFormat;
    }
    
    public void setTimeFormat(String timeFormat) {
        this.timeFormat = timeFormat;
    }
    
    public String getCurrencyCode() {
        return currencyCode;
    }
    
    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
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

