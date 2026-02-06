package com.mybuz.reporting.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reports", indexes = {
    @Index(name = "idx_reports_entity", columnList = "entity_type"),
    @Index(name = "idx_reports_category", columnList = "category"),
    @Index(name = "idx_reports_active", columnList = "is_active")
})
public class Report {
    
    public enum ReportType {
        TABLE,
        CHART,
        SUMMARY,
        DETAILED,
        COMPARISON,
        TREND
    }
    
    public enum ChartType {
        BAR,
        LINE,
        PIE,
        AREA,
        COLUMN,
        DONUT,
        STACKED_BAR,
        STACKED_COLUMN
    }
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Column(name = "report_name", nullable = false, length = 255)
    private String reportName;
    
    @Column(name = "description", length = 1000)
    private String description;
    
    @NotBlank
    @Column(name = "entity_type", nullable = false, length = 100)
    private String entityType;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "report_type", nullable = false, length = 50)
    private ReportType reportType;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "chart_type", length = 50)
    private ChartType chartType;
    
    @Column(name = "query_config", columnDefinition = "TEXT", nullable = false)
    private String queryConfig; // JSON configuration
    
    @Column(name = "filter_criteria", columnDefinition = "TEXT")
    private String filterCriteria; // JSON filter criteria
    
    @Column(name = "group_by_fields", columnDefinition = "TEXT")
    private String groupByFields; // JSON array
    
    @Column(name = "aggregation_fields", columnDefinition = "TEXT")
    private String aggregationFields; // JSON array with aggregation functions
    
    @Column(name = "sort_config", columnDefinition = "TEXT")
    private String sortConfig; // JSON sort configuration
    
    @Column(name = "category", length = 100)
    private String category;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "is_shared", nullable = false)
    private Boolean isShared = false;
    
    @Column(name = "is_scheduled", nullable = false)
    private Boolean isScheduled = false;
    
    @Column(name = "schedule_config", columnDefinition = "TEXT")
    private String scheduleConfig; // JSON schedule configuration
    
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
    
    public ReportType getReportType() {
        return reportType;
    }
    
    public void setReportType(ReportType reportType) {
        this.reportType = reportType;
    }
    
    public ChartType getChartType() {
        return chartType;
    }
    
    public void setChartType(ChartType chartType) {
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

