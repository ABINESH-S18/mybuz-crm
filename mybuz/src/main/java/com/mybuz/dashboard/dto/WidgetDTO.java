package com.mybuz.dashboard.dto;

import com.mybuz.dashboard.model.DashboardWidget;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public class WidgetDTO {
    private UUID id;
    private UUID dashboardId;
    private DashboardWidget.WidgetType widgetType;
    private String widgetTitle;
    private Integer positionX;
    private Integer positionY;
    private Integer width;
    private Integer height;
    private String dataSource; // JSON
    private String displayConfig; // JSON
    private String filterConfig; // JSON
    private Integer refreshInterval;
    private Integer displayOrder;
    private Boolean isVisible = true;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Transient fields for runtime
    private Map<String, Object> data;
    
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
    
    public DashboardWidget.WidgetType getWidgetType() {
        return widgetType;
    }
    
    public void setWidgetType(DashboardWidget.WidgetType widgetType) {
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
    
    public Map<String, Object> getData() {
        return data;
    }
    
    public void setData(Map<String, Object> data) {
        this.data = data;
    }
}

