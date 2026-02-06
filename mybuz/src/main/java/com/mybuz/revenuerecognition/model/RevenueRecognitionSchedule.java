package com.mybuz.revenuerecognition.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.GenericGenerator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "revenue_recognition_schedules")
public class RevenueRecognitionSchedule {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recognition_rule_id", nullable = false)
    private RevenueRecognitionRule recognitionRule;
    
    @NotNull
    @Column(name = "entity_id", nullable = false)
    private UUID entityId; // Invoice ID, Order ID, Contract ID
    
    @Column(name = "entity_type", length = 50, nullable = false)
    private String entityType;
    
    @NotNull
    @Column(name = "total_amount", precision = 18, scale = 2, nullable = false)
    private BigDecimal totalAmount;
    
    @NotNull
    @Column(name = "recognized_amount", precision = 18, scale = 2, nullable = false)
    private BigDecimal recognizedAmount = BigDecimal.ZERO;
    
    @NotNull
    @Column(name = "deferred_amount", precision = 18, scale = 2, nullable = false)
    private BigDecimal deferredAmount;
    
    @Column(name = "recognition_date", nullable = false)
    private LocalDate recognitionDate;
    
    @Column(name = "scheduled_date", nullable = false)
    private LocalDate scheduledDate;
    
    @Column(name = "period_number")
    private Integer periodNumber; // For multi-period recognition
    
    @Column(name = "status", length = 50, nullable = false)
    private String status; // Scheduled, Recognized, Cancelled
    
    @Column(name = "recognized_date")
    private LocalDate recognizedDate;
    
    @Column(name = "account_id")
    private UUID accountId;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "Scheduled";
        }
        if (deferredAmount == null) {
            deferredAmount = totalAmount.subtract(recognizedAmount);
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        if (deferredAmount == null && totalAmount != null && recognizedAmount != null) {
            deferredAmount = totalAmount.subtract(recognizedAmount);
        }
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public RevenueRecognitionRule getRecognitionRule() {
        return recognitionRule;
    }
    
    public void setRecognitionRule(RevenueRecognitionRule recognitionRule) {
        this.recognitionRule = recognitionRule;
    }
    
    public UUID getEntityId() {
        return entityId;
    }
    
    public void setEntityId(UUID entityId) {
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
    
    public UUID getAccountId() {
        return accountId;
    }
    
    public void setAccountId(UUID accountId) {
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

