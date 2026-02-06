package com.mybuz.reporting.dto;

import com.mybuz.reporting.model.Report;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.UUID;

public class ReportDTO {
    private UUID id;
    
    @NotBlank
    private String reportName;
    
    private String description;
    
    @NotBlank
    private String entityType;
    
    @NotNull
    private Report.ReportType reportType;
    
    private Report.ChartType chartType;
    
    @NotBlank
    private String queryConfig; // JSON
    
    private String filterCriteria; // JSON
    private String groupByFields; // JSON array
    private String aggregationFields; // JSON array
    private String sortConfig; // JSON
    private String category;
    private Boolean isActive = true;
    private Boolean isShared = false;
    private Boolean isScheduled = false;
    private String scheduleConfig; // JSON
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
    
    public String getReportName() {
        return reportName;
    }
    
    public void setReportName(String reportName) {
        this.reportName = reportName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public Report.ReportType getReportType() {
        return reportType;
    }
    
    public void setReportType(Report.ReportType reportType) {
        this.reportType = reportType;
    }
    
    public Report.ChartType getChartType() {
        return chartType;
    }
    
    public void setChartType(Report.ChartType chartType) {
        this.chartType = chartType;
    }
    
    public String getQueryConfig() {
        return queryConfig;
    }
    
    public void setQueryConfig(String queryConfig) {
        this.queryConfig = queryConfig;
    }
    
    public String getFilterCriteria() {
        return filterCriteria;
    }
    
    public void setFilterCriteria(String filterCriteria) {
        this.filterCriteria = filterCriteria;
    }
    
    public String getGroupByFields() {
        return groupByFields;
    }
    
    public void setGroupByFields(String groupByFields) {
        this.groupByFields = groupByFields;
    }
    
    public String getAggregationFields() {
        return aggregationFields;
    }
    
    public void setAggregationFields(String aggregationFields) {
        this.aggregationFields = aggregationFields;
    }
    
    public String getSortConfig() {
        return sortConfig;
    }
    
    public void setSortConfig(String sortConfig) {
        this.sortConfig = sortConfig;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public Boolean getIsShared() {
        return isShared;
    }
    
    public void setIsShared(Boolean isShared) {
        this.isShared = isShared;
    }
    
    public Boolean getIsScheduled() {
        return isScheduled;
    }
    
    public void setIsScheduled(Boolean isScheduled) {
        this.isScheduled = isScheduled;
    }
    
    public String getScheduleConfig() {
        return scheduleConfig;
    }
    
    public void setScheduleConfig(String scheduleConfig) {
        this.scheduleConfig = scheduleConfig;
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

