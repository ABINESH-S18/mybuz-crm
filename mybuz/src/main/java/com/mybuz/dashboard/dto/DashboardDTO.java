package com.mybuz.dashboard.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class DashboardDTO {
    private UUID id;
    
    @NotBlank
    private String dashboardName;
    
    private String description;
    private String userId;
    
    @NotBlank
    private String layoutConfig; // JSON
    
    @NotBlank
    private String widgetConfigs; // JSON array
    
    private Integer refreshInterval;
    private Boolean isDefault = false;
    private Boolean isShared = false;
    private Boolean isActive = true;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Transient fields for frontend
    private List<WidgetDTO> widgets;
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getDashboardName() {
        return dashboardName;
    }
    
    public void setDashboardName(String dashboardName) {
        this.dashboardName = dashboardName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getLayoutConfig() {
        return layoutConfig;
    }
    
    public void setLayoutConfig(String layoutConfig) {
        this.layoutConfig = layoutConfig;
    }
    
    public String getWidgetConfigs() {
        return widgetConfigs;
    }
    
    public void setWidgetConfigs(String widgetConfigs) {
        this.widgetConfigs = widgetConfigs;
    }
    
    public Integer getRefreshInterval() {
        return refreshInterval;
    }
    
    public void setRefreshInterval(Integer refreshInterval) {
        this.refreshInterval = refreshInterval;
    }
    
    public Boolean getIsDefault() {
        return isDefault;
    }
    
    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }
    
    public Boolean getIsShared() {
        return isShared;
    }
    
    public void setIsShared(Boolean isShared) {
        this.isShared = isShared;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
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
    
    public List<WidgetDTO> getWidgets() {
        return widgets;
    }
    
    public void setWidgets(List<WidgetDTO> widgets) {
        this.widgets = widgets;
    }
}

