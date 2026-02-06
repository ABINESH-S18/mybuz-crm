package com.mybuz.scheduledreports.dto;

import com.mybuz.scheduledreports.model.ScheduledReport;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class ScheduledReportDTO {
    private UUID id;
    
    @NotBlank
    private String scheduleName;
    
    private String description;
    
    @NotNull
    private UUID reportId;
    
    @NotBlank
    private String userId;
    
    @NotNull
    private ScheduledReport.ScheduleFrequency frequency;
    
    private String cronExpression;
    private String scheduleTime;
    private Integer scheduleDay;
    
    @NotNull
    private ScheduledReport.DeliveryFormat deliveryFormat;
    
    @NotNull
    private List<String> recipientEmails;
    
    private String emailSubject;
    private String emailBody;
    private String reportParameters; // JSON
    
    private Boolean isActive = true;
    private LocalDateTime lastExecutedAt;
    private LocalDateTime nextExecutionAt;
    private Integer executionCount = 0;
    private Integer failureCount = 0;
    private String lastError;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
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
    
    public ScheduledReport.ScheduleFrequency getFrequency() {
        return frequency;
    }
    
    public void setFrequency(ScheduledReport.ScheduleFrequency frequency) {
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
    
    public ScheduledReport.DeliveryFormat getDeliveryFormat() {
        return deliveryFormat;
    }
    
    public void setDeliveryFormat(ScheduledReport.DeliveryFormat deliveryFormat) {
        this.deliveryFormat = deliveryFormat;
    }
    
    public List<String> getRecipientEmails() {
        return recipientEmails;
    }
    
    public void setRecipientEmails(List<String> recipientEmails) {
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

