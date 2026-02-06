package com.mybuz.revenuerecognition.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class RevenueRecognitionScheduleDTO {
    private String id;
    private String recognitionRuleId;
    private String entityId;
    private String entityType;
    private BigDecimal totalAmount;
    private BigDecimal recognizedAmount;
    private BigDecimal deferredAmount;
    private LocalDate recognitionDate;
    private LocalDate scheduledDate;
    private Integer periodNumber;
    private String status;
    private LocalDate recognizedDate;
    private String accountId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getRecognitionRuleId() {
        return recognitionRuleId;
    }
    
    public void setRecognitionRuleId(String recognitionRuleId) {
        this.recognitionRuleId = recognitionRuleId;
    }
    
    public String getEntityId() {
        return entityId;
    }
    
    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }
    
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public BigDecimal getRecognizedAmount() {
        return recognizedAmount;
    }
    
    public void setRecognizedAmount(BigDecimal recognizedAmount) {
        this.recognizedAmount = recognizedAmount;
    }
    
    public BigDecimal getDeferredAmount() {
        return deferredAmount;
    }
    
    public void setDeferredAmount(BigDecimal deferredAmount) {
        this.deferredAmount = deferredAmount;
    }
    
    public LocalDate getRecognitionDate() {
        return recognitionDate;
    }
    
    public void setRecognitionDate(LocalDate recognitionDate) {
        this.recognitionDate = recognitionDate;
    }
    
    public LocalDate getScheduledDate() {
        return scheduledDate;
    }
    
    public void setScheduledDate(LocalDate scheduledDate) {
        this.scheduledDate = scheduledDate;
    }
    
    public Integer getPeriodNumber() {
        return periodNumber;
    }
    
    public void setPeriodNumber(Integer periodNumber) {
        this.periodNumber = periodNumber;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public LocalDate getRecognizedDate() {
        return recognizedDate;
    }
    
    public void setRecognizedDate(LocalDate recognizedDate) {
        this.recognizedDate = recognizedDate;
    }
    
    public String getAccountId() {
        return accountId;
    }
    
    public void setAccountId(String accountId) {
        this.accountId = accountId;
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

