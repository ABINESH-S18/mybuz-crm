package com.mybuz.theme.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "user_themes", indexes = {
    @Index(name = "idx_user_themes_user", columnList = "user_id", unique = true)
})
public class UserTheme {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Column(name = "user_id", unique = true, nullable = false, length = 255)
    private String userId;
    
    @NotNull
    @Column(name = "theme_id", nullable = false)
    private UUID themeId;
    
    @Column(name = "custom_overrides", columnDefinition = "TEXT")
    private String customOverrides; // JSON for custom theme overrides
    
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
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public UUID getThemeId() {
        return themeId;
    }
    
    public void setThemeId(UUID themeId) {
        this.themeId = themeId;
    }
    
    public String getCustomOverrides() {
        return customOverrides;
    }
    
    public void setCustomOverrides(String customOverrides) {
        this.customOverrides = customOverrides;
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

