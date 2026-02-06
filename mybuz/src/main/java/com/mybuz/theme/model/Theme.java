package com.mybuz.theme.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "themes", indexes = {
    @Index(name = "idx_themes_name", columnList = "name"),
    @Index(name = "idx_themes_is_system", columnList = "is_system")
})
public class Theme {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Column(name = "name", nullable = false, length = 255)
    private String name;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "is_system", nullable = false)
    private Boolean isSystem = false; // System themes cannot be deleted
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "primary_color", length = 7)
    private String primaryColor = "#3498db"; // Hex color
    
    @Column(name = "secondary_color", length = 7)
    private String secondaryColor = "#2ecc71";
    
    @Column(name = "accent_color", length = 7)
    private String accentColor = "#e74c3c";
    
    @Column(name = "background_color", length = 7)
    private String backgroundColor = "#ffffff";
    
    @Column(name = "text_color", length = 7)
    private String textColor = "#333333";
    
    @Column(name = "border_color", length = 7)
    private String borderColor = "#e0e0e0";
    
    @Column(name = "font_family", length = 255)
    private String fontFamily = "Arial, sans-serif";
    
    @Column(name = "font_size", length = 50)
    private String fontSize = "14px";
    
    @Column(name = "border_radius", length = 50)
    private String borderRadius = "4px";
    
    @Column(name = "spacing_unit", length = 50)
    private String spacingUnit = "8px";
    
    @Column(name = "logo_url", length = 1000)
    private String logoUrl;
    
    @Column(name = "favicon_url", length = 1000)
    private String faviconUrl;
    
    @Column(name = "custom_css", columnDefinition = "TEXT")
    private String customCss; // Additional custom CSS
    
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
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Boolean getIsSystem() {
        return isSystem;
    }
    
    public void setIsSystem(Boolean isSystem) {
        this.isSystem = isSystem;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public String getPrimaryColor() {
        return primaryColor;
    }
    
    public void setPrimaryColor(String primaryColor) {
        this.primaryColor = primaryColor;
    }
    
    public String getSecondaryColor() {
        return secondaryColor;
    }
    
    public void setSecondaryColor(String secondaryColor) {
        this.secondaryColor = secondaryColor;
    }
    
    public String getAccentColor() {
        return accentColor;
    }
    
    public void setAccentColor(String accentColor) {
        this.accentColor = accentColor;
    }
    
    public String getBackgroundColor() {
        return backgroundColor;
    }
    
    public void setBackgroundColor(String backgroundColor) {
        this.backgroundColor = backgroundColor;
    }
    
    public String getTextColor() {
        return textColor;
    }
    
    public void setTextColor(String textColor) {
        this.textColor = textColor;
    }
    
    public String getBorderColor() {
        return borderColor;
    }
    
    public void setBorderColor(String borderColor) {
        this.borderColor = borderColor;
    }
    
    public String getFontFamily() {
        return fontFamily;
    }
    
    public void setFontFamily(String fontFamily) {
        this.fontFamily = fontFamily;
    }
    
    public String getFontSize() {
        return fontSize;
    }
    
    public void setFontSize(String fontSize) {
        this.fontSize = fontSize;
    }
    
    public String getBorderRadius() {
        return borderRadius;
    }
    
    public void setBorderRadius(String borderRadius) {
        this.borderRadius = borderRadius;
    }
    
    public String getSpacingUnit() {
        return spacingUnit;
    }
    
    public void setSpacingUnit(String spacingUnit) {
        this.spacingUnit = spacingUnit;
    }
    
    public String getLogoUrl() {
        return logoUrl;
    }
    
    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }
    
    public String getFaviconUrl() {
        return faviconUrl;
    }
    
    public void setFaviconUrl(String faviconUrl) {
        this.faviconUrl = faviconUrl;
    }
    
    public String getCustomCss() {
        return customCss;
    }
    
    public void setCustomCss(String customCss) {
        this.customCss = customCss;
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

