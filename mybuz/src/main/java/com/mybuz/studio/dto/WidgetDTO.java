package com.mybuz.studio.dto;

import com.mybuz.studio.model.Widget;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.UUID;

public class WidgetDTO {
    private UUID id;
    
    @NotBlank
    private String widgetName;
    
    @NotBlank
    private String displayName;
    
    private String description;
    private Widget.WidgetType widgetType;
    private String componentPath;
    private Object widgetConfig;
    private Boolean isSystem;
    private Boolean isActive;
    private String icon;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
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
    
    public Widget.WidgetType getWidgetType() {
        return widgetType;
    }
    
    public void setWidgetType(Widget.WidgetType widgetType) {
        this.widgetType = widgetType;
    }
    
    public String getComponentPath() {
        return componentPath;
    }
    
    public void setComponentPath(String componentPath) {
        this.componentPath = componentPath;
    }
    
    public Object getWidgetConfig() {
        return widgetConfig;
    }
    
    public void setWidgetConfig(Object widgetConfig) {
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
}

