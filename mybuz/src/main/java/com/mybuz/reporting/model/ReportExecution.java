package com.mybuz.reporting.model;

import jakarta.persistence.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "report_executions", indexes = {
    @Index(name = "idx_report_executions_report", columnList = "report_id"),
    @Index(name = "idx_report_executions_user", columnList = "executed_by"),
    @Index(name = "idx_report_executions_date", columnList = "executed_at")
})
public class ReportExecution {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @Column(name = "report_id", nullable = false)
    private UUID reportId;
    
    @Column(name = "executed_by", length = 255)
    private String executedBy;
    
    @Column(name = "execution_time_ms")
    private Long executionTimeMs;
    
    @Column(name = "record_count")
    private Integer recordCount;
    
    @Column(name = "output_format", length = 50)
    private String outputFormat; // JSON, CSV, PDF, XLSX
    
    @Column(name = "output_file_path", length = 1000)
    private String outputFilePath;
    
    @Column(name = "parameters", columnDefinition = "TEXT")
    private String parameters; // JSON parameters used
    
    @Column(name = "executed_at", nullable = false, updatable = false)
    private LocalDateTime executedAt;
    
    @PrePersist
    protected void onCreate() {
        executedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public UUID getReportId() {
        return reportId;
    }
    
    public void setReportId(UUID reportId) {
        this.reportId = reportId;
    }
    
    public String getExecutedBy() {
        return executedBy;
    }
    
    public void setExecutedBy(String executedBy) {
        this.executedBy = executedBy;
    }
    
    public Long getExecutionTimeMs() {
        return executionTimeMs;
    }
    
    public void setExecutionTimeMs(Long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }
    
    public Integer getRecordCount() {
        return recordCount;
    }
    
    public void setRecordCount(Integer recordCount) {
        this.recordCount = recordCount;
    }
    
    public String getOutputFormat() {
        return outputFormat;
    }
    
    public void setOutputFormat(String outputFormat) {
        this.outputFormat = outputFormat;
    }
    
    public String getOutputFilePath() {
        return outputFilePath;
    }
    
    public void setOutputFilePath(String outputFilePath) {
        this.outputFilePath = outputFilePath;
    }
    
    public String getParameters() {
        return parameters;
    }
    
    public void setParameters(String parameters) {
        this.parameters = parameters;
    }
    
    public LocalDateTime getExecutedAt() {
        return executedAt;
    }
    
    public void setExecutedAt(LocalDateTime executedAt) {
        this.executedAt = executedAt;
    }
}

