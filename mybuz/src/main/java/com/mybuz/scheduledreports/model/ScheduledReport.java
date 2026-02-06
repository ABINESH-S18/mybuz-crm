package com.mybuz.scheduledreports.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "scheduled_reports", indexes = {
    @Index(name = "idx_scheduled_reports_user", columnList = "user_id"),
    @Index(name = "idx_scheduled_reports_active", columnList = "is_active"),
    @Index(name = "idx_scheduled_reports_report", columnList = "report_id")
})
public class ScheduledReport {
    
    public enum ScheduleFrequency {
        DAILY,
        WEEKLY,
        MONTHLY,
        QUARTERLY,
        YEARLY,
        CUSTOM
    }
    
    public enum DeliveryFormat {
        PDF,
        EXCEL,
        CSV,
        JSON
    }
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Column(name = "schedule_name", nullable = false, length = 255)
    private String scheduleName;
    
    @Column(name = "description", length = 1000)
    private String description;
    
    @Column(name = "report_id", nullable = false)
    private UUID reportId;
    
    @Column(name = "user_id", nullable = false, length = 255)
    private String userId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "frequency", nullable = false, length = 50)
    private ScheduleFrequency frequency;
    
    @Column(name = "cron_expression", length = 100)
    private String cronExpression; // For CUSTOM frequency
    
    @Column(name = "schedule_time", length = 10)
    private String scheduleTime; // HH:mm format
    
    @Column(name = "schedule_day")
    private Integer scheduleDay; // Day of week (1-7) or day of month (1-31)
    
    @Column(name = "delivery_format", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private DeliveryFormat deliveryFormat = DeliveryFormat.PDF;
    
    @Column(name = "recipient_emails", columnDefinition = "TEXT", nullable = false)
    private String recipientEmails; // JSON array of email addresses
    
    @Column(name = "email_subject", length = 500)
    private String emailSubject;
    
    @Column(name = "email_body", columnDefinition = "TEXT")
    private String emailBody;
    
    @Column(name = "report_parameters", columnDefinition = "TEXT")
    private String reportParameters; // JSON parameters for report execution
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "last_executed_at")
    private LocalDateTime lastExecutedAt;
    
    @Column(name = "next_execution_at")
    private LocalDateTime nextExecutionAt;
    
    @Column(name = "execution_count")
    private Integer executionCount = 0;
    
    @Column(name = "failure_count")
    private Integer failureCount = 0;
    
    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;
    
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
    
    public String getScheduleName() {
        return scheduleName;
    }
    
    public void setScheduleName(String scheduleName) {
        this.scheduleName = scheduleName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public UUID getReportId() {
        return reportId;
    }
    
    public void setReportId(UUID reportId) {
        this.reportId = reportId;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public ScheduleFrequency getFrequency() {
        return frequency;
    }
    
    public void setFrequency(ScheduleFrequency frequency) {
        this.frequency = frequency;
    }
    
    public String getCronExpression() {
        return cronExpression;
    }
    
    public void setCronExpression(String cronExpression) {
        this.cronExpression = cronExpression;
    }
    
    public String getScheduleTime() {
        return scheduleTime;
    }
    
    public void setScheduleTime(String scheduleTime) {
        this.scheduleTime = scheduleTime;
    }
    
    public Integer getScheduleDay() {
        return scheduleDay;
    }
    
    public void setScheduleDay(Integer scheduleDay) {
        this.scheduleDay = scheduleDay;
    }
    
    public DeliveryFormat getDeliveryFormat() {
        return deliveryFormat;
    }
    
    public void setDeliveryFormat(DeliveryFormat deliveryFormat) {
        this.deliveryFormat = deliveryFormat;
    }
    
    public String getRecipientEmails() {
        return recipientEmails;
    }
    
    public void setRecipientEmails(String recipientEmails) {
        this.recipientEmails = recipientEmails;
    }
    
    public String getEmailSubject() {
        return emailSubject;
    }
    
    public void setEmailSubject(String emailSubject) {
        this.emailSubject = emailSubject;
    }
    
    public String getEmailBody() {
        return emailBody;
    }
    
    public void setEmailBody(String emailBody) {
        this.emailBody = emailBody;
    }
    
    public String getReportParameters() {
        return reportParameters;
    }
    
    public void setReportParameters(String reportParameters) {
        this.reportParameters = reportParameters;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public LocalDateTime getLastExecutedAt() {
        return lastExecutedAt;
    }
    
    public void setLastExecutedAt(LocalDateTime lastExecutedAt) {
        this.lastExecutedAt = lastExecutedAt;
    }
    
    public LocalDateTime getNextExecutionAt() {
        return nextExecutionAt;
    }
    
    public void setNextExecutionAt(LocalDateTime nextExecutionAt) {
        this.nextExecutionAt = nextExecutionAt;
    }
    
    public Integer getExecutionCount() {
        return executionCount;
    }
    
    public void setExecutionCount(Integer executionCount) {
        this.executionCount = executionCount;
    }
    
    public Integer getFailureCount() {
        return failureCount;
    }
    
    public void setFailureCount(Integer failureCount) {
        this.failureCount = failureCount;
    }
    
    public String getLastError() {
        return lastError;
    }
    
    public void setLastError(String lastError) {
        this.lastError = lastError;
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

