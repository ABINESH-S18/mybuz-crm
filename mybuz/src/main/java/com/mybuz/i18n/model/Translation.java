package com.mybuz.i18n.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "translations", indexes = {
    @Index(name = "idx_translations_language", columnList = "language_code"),
    @Index(name = "idx_translations_key", columnList = "translation_key"),
    @Index(name = "idx_translations_unique", columnList = "language_code, translation_key", unique = true)
})
public class Translation {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Column(name = "language_code", nullable = false, length = 10)
    private String languageCode;
    
    @NotBlank
    @Column(name = "translation_key", nullable = false, length = 500)
    private String translationKey; // e.g., "common.save", "account.name"
    
    @Column(name = "translation_value", columnDefinition = "TEXT", nullable = false)
    private String translationValue; // The translated text
    
    @Column(name = "module", length = 100)
    private String module; // Module/component name (e.g., "common", "account", "contact")
    
    @Column(name = "context", length = 500)
    private String context; // Additional context for the translation
    
    @Column(name = "is_verified", nullable = false)
    private Boolean isVerified = false; // Translation verified by translator
    
    @Column(name = "created_by", length = 255)
    private String createdBy;
    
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
    
    public String getLanguageCode() {
        return languageCode;
    }
    
    public void setLanguageCode(String languageCode) {
        this.languageCode = languageCode;
    }
    
    public String getTranslationKey() {
        return translationKey;
    }
    
    public void setTranslationKey(String translationKey) {
        this.translationKey = translationKey;
    }
    
    public String getTranslationValue() {
        return translationValue;
    }
    
    public void setTranslationValue(String translationValue) {
        this.translationValue = translationValue;
    }
    
    public String getModule() {
        return module;
    }
    
    public void setModule(String module) {
        this.module = module;
    }
    
    public String getContext() {
        return context;
    }
    
    public void setContext(String context) {
        this.context = context;
    }
    
    public Boolean getIsVerified() {
        return isVerified;
    }
    
    public void setIsVerified(Boolean isVerified) {
        this.isVerified = isVerified;
    }
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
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

