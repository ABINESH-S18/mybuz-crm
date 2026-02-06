package com.mybuz.scheduledreports.model;

import jakarta.persistence.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "report_execution_history", indexes = {
    @Index(name = "idx_exec_history_schedule", columnList = "scheduled_report_id"),
    @Index(name = "idx_exec_history_date", columnList = "executed_at"),
    @Index(name = "idx_exec_history_status", columnList = "status")
})
public class ReportExecutionHistory {
    
    public enum ExecutionStatus {
        SUCCESS,
        FAILED,
        IN_PROGRESS
    }
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @Column(name = "scheduled_report_id", nullable = false)
    private UUID scheduledReportId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private ExecutionStatus status;
    
    @Column(name = "executed_at", nullable = false, updatable = false)
    private LocalDateTime executedAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    @Column(name = "execution_time_ms")
    private Long executionTimeMs;
    
    @Column(name = "output_file_path", length = 1000)
    private String outputFilePath;
    
    @Column(name = "recipient_emails", columnDefinition = "TEXT")
    private String recipientEmails; // JSON array
    
    @Column(name = "email_sent")
    private Boolean emailSent = false;
    
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;
    
    @Column(name = "record_count")
    private Integer recordCount;
    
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
    
    public UUID getScheduledReportId() {
        return scheduledReportId;
    }
    
    public void setScheduledReportId(UUID scheduledReportId) {
        this.scheduledReportId = scheduledReportId;
    }
    
    public ExecutionStatus getStatus() {
        return status;
    }
    
    public void setStatus(ExecutionStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getExecutedAt() {
        return executedAt;
    }
    
    public void setExecutedAt(LocalDateTime executedAt) {
        this.executedAt = executedAt;
    }
    
    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
    
    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
    
    public Long getExecutionTimeMs() {
        return executionTimeMs;
    }
    
    public void setExecutionTimeMs(Long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }
    
    public String getOutputFilePath() {
        return outputFilePath;
    }
    
    public void setOutputFilePath(String outputFilePath) {
        this.outputFilePath = outputFilePath;
    }
    
    public String getRecipientEmails() {
        return recipientEmails;
    }
    
    public void setRecipientEmails(String recipientEmails) {
        this.recipientEmails = recipientEmails;
    }
    
    public Boolean getEmailSent() {
        return emailSent;
    }
    
    public void setEmailSent(Boolean emailSent) {
        this.emailSent = emailSent;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public Integer getRecordCount() {
        return recordCount;
    }
    
    public void setRecordCount(Integer recordCount) {
        this.recordCount = recordCount;
    }
}

