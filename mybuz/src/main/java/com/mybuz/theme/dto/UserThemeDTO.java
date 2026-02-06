package com.mybuz.theme.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public class UserThemeDTO {
    private UUID id;
    
    @NotBlank
    private String userId;
    
    @NotNull
    private UUID themeId;
    
    private Map<String, Object> customOverrides; // JSON object for custom overrides
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Transient fields
    private ThemeDTO theme; // Full theme data
    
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
    
    public Map<String, Object> getCustomOverrides() {
        return customOverrides;
    }
    
    public void setCustomOverrides(Map<String, Object> customOverrides) {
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
    
    public ThemeDTO getTheme() {
        return theme;
    }
    
    public void setTheme(ThemeDTO theme) {
        this.theme = theme;
    }
}

