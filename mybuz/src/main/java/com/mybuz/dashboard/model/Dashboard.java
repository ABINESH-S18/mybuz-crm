package com.mybuz.dashboard.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "dashboards", indexes = {
    @Index(name = "idx_dashboards_user", columnList = "user_id"),
    @Index(name = "idx_dashboards_shared", columnList = "is_shared"),
    @Index(name = "idx_dashboards_default", columnList = "is_default")
})
public class Dashboard {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Column(name = "dashboard_name", nullable = false, length = 255)
    private String dashboardName;
    
    @Column(name = "description", length = 1000)
    private String description;
    
    @Column(name = "user_id", length = 255)
    private String userId;
    
    @Column(name = "layout_config", columnDefinition = "TEXT", nullable = false)
    private String layoutConfig; // JSON grid layout configuration
    
    @Column(name = "widget_configs", columnDefinition = "TEXT", nullable = false)
    private String widgetConfigs; // JSON array of widget configurations
    
    @Column(name = "refresh_interval")
    private Integer refreshInterval; // Seconds, null = no auto-refresh
    
    @Column(name = "is_default", nullable = false)
    private Boolean isDefault = false;
    
    @Column(name = "is_shared", nullable = false)
    private Boolean isShared = false;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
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
}

