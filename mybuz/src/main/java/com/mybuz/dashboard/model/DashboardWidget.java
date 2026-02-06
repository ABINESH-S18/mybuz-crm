package com.mybuz.dashboard.model;

import jakarta.persistence.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "dashboard_widgets", indexes = {
    @Index(name = "idx_widgets_dashboard", columnList = "dashboard_id"),
    @Index(name = "idx_widgets_type", columnList = "widget_type")
})
public class DashboardWidget {
    
    public enum WidgetType {
        METRIC,
        CHART,
        TABLE,
        LIST,
        KANBAN,
        CALENDAR,
        MAP,
        ACTIVITY_FEED,
        CUSTOM
    }
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @Column(name = "dashboard_id", nullable = false)
    private UUID dashboardId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "widget_type", nullable = false, length = 50)
    private WidgetType widgetType;
    
    @Column(name = "widget_title", nullable = false, length = 255)
    private String widgetTitle;
    
    @Column(name = "position_x", nullable = false)
    private Integer positionX;
    
    @Column(name = "position_y", nullable = false)
    private Integer positionY;
    
    @Column(name = "width", nullable = false)
    private Integer width;
    
    @Column(name = "height", nullable = false)
    private Integer height;
    
    @Column(name = "data_source", columnDefinition = "TEXT")
    private String dataSource; // JSON data source configuration
    
    @Column(name = "display_config", columnDefinition = "TEXT")
    private String displayConfig; // JSON display configuration
    
    @Column(name = "filter_config", columnDefinition = "TEXT")
    private String filterConfig; // JSON filter configuration
    
    @Column(name = "refresh_interval")
    private Integer refreshInterval; // Seconds, null = inherit from dashboard
    
    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;
    
    @Column(name = "is_visible", nullable = false)
    private Boolean isVisible = true;
    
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
    
    public UUID getDashboardId() {
        return dashboardId;
    }
    
    public void setDashboardId(UUID dashboardId) {
        this.dashboardId = dashboardId;
    }
    
    public WidgetType getWidgetType() {
        return widgetType;
    }
    
    public void setWidgetType(WidgetType widgetType) {
        this.widgetType = widgetType;
    }
    
    public String getWidgetTitle() {
        return widgetTitle;
    }
    
    public void setWidgetTitle(String widgetTitle) {
        this.widgetTitle = widgetTitle;
    }
    
    public Integer getPositionX() {
        return positionX;
    }
    
    public void setPositionX(Integer positionX) {
        this.positionX = positionX;
    }
    
    public Integer getPositionY() {
        return positionY;
    }
    
    public void setPositionY(Integer positionY) {
        this.positionY = positionY;
    }
    
    public Integer getWidth() {
        return width;
    }
    
    public void setWidth(Integer width) {
        this.width = width;
    }
    
    public Integer getHeight() {
        return height;
    }
    
    public void setHeight(Integer height) {
        this.height = height;
    }
    
    public String getDataSource() {
        return dataSource;
    }
    
    public void setDataSource(String dataSource) {
        this.dataSource = dataSource;
    }
    
    public String getDisplayConfig() {
        return displayConfig;
    }
    
    public void setDisplayConfig(String displayConfig) {
        this.displayConfig = displayConfig;
    }
    
    public String getFilterConfig() {
        return filterConfig;
    }
    
    public void setFilterConfig(String filterConfig) {
        this.filterConfig = filterConfig;
    }
    
    public Integer getRefreshInterval() {
        return refreshInterval;
    }
    
    public void setRefreshInterval(Integer refreshInterval) {
        this.refreshInterval = refreshInterval;
    }
    
    public Integer getDisplayOrder() {
        return displayOrder;
    }
    
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
    
    public Boolean getIsVisible() {
        return isVisible;
    }
    
    public void setIsVisible(Boolean isVisible) {
        this.isVisible = isVisible;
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

