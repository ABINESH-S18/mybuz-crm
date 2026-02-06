package com.mybuz.studio.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "widgets", indexes = {
    @Index(name = "idx_widgets_type", columnList = "widget_type"),
    @Index(name = "idx_widgets_active", columnList = "is_active")
})
public class Widget {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Column(name = "widget_name", unique = true, nullable = false, length = 100)
    private String widgetName; // e.g., "recent_activities", "related_records"
    
    @NotBlank
    @Column(name = "display_name", nullable = false, length = 255)
    private String displayName;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "widget_type", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private WidgetType widgetType;
    
    @Column(name = "component_path", length = 500)
    private String componentPath; // Angular component path
    
    @Column(name = "widget_config", columnDefinition = "TEXT")
    private String widgetConfig; // JSON for widget configuration
    
    @Column(name = "is_system", nullable = false)
    private Boolean isSystem = false;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "icon", length = 100)
    private String icon;
    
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
    
    public String getWidgetName() {
        return widgetName;
    }
    
    public void setWidgetName(String widgetName) {
        this.widgetName = widgetName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public WidgetType getWidgetType() {
        return widgetType;
    }
    
    public void setWidgetType(WidgetType widgetType) {
        this.widgetType = widgetType;
    }
    
    public String getComponentPath() {
        return componentPath;
    }
    
    public void setComponentPath(String componentPath) {
        this.componentPath = componentPath;
    }
    
    public String getWidgetConfig() {
        return widgetConfig;
    }
    
    public void setWidgetConfig(String widgetConfig) {
        this.widgetConfig = widgetConfig;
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
    
    public String getIcon() {
        return icon;
    }
    
    public void setIcon(String icon) {
        this.icon = icon;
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
    
    public enum WidgetType {
        CHART, TABLE, LIST, FORM, CALENDAR, MAP, ACTIVITY_FEED, RELATED_RECORDS, 
        NOTES, ATTACHMENTS, CUSTOM
    }
}

