package com.mybuz.commission.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.GenericGenerator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "commissions")
public class Commission {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotNull
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    
    @Column(name = "commission_plan_id")
    private UUID commissionPlanId;
    
    @Column(name = "entity_type", length = 50, nullable = false)
    private String entityType; // Invoice, Order, Opportunity
    
    @NotNull
    @Column(name = "entity_id", nullable = false)
    private UUID entityId;
    
    @Column(name = "entity_number", length = 255)
    private String entityNumber;
    
    @NotNull
    @Column(name = "base_amount", precision = 18, scale = 2, nullable = false)
    private BigDecimal baseAmount; // Invoice/Order amount
    
    @NotNull
    @Column(name = "commission_rate", precision = 5, scale = 2, nullable = false)
    private BigDecimal commissionRate; // Percentage
    
    @NotNull
    @Column(name = "commission_amount", precision = 18, scale = 2, nullable = false)
    private BigDecimal commissionAmount;
    
    @Column(name = "tier_number")
    private Integer tierNumber;
    
    @Column(name = "commission_date", nullable = false)
    private LocalDate commissionDate;
    
    @Column(name = "period", length = 50)
    private String period; // Monthly, Quarterly, Yearly
    
    @Column(name = "period_start_date")
    private LocalDate periodStartDate;
    
    @Column(name = "period_end_date")
    private LocalDate periodEndDate;
    
    @Column(name = "status", length = 50, nullable = false)
    private String status; // Pending, Approved, Paid, Cancelled
    
    @Column(name = "payment_date")
    private LocalDate paymentDate;
    
    @Column(name = "payment_reference", length = 255)
    private String paymentReference;
    
    @Column(name = "account_id")
    private UUID accountId;
    
    @Column(name = "opportunity_id")
    private UUID opportunityId;
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "created_by")
    private UUID createdBy;
    
    @Column(name = "updated_by")
    private UUID updatedBy;
    
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "Pending";
        }
        if (commissionDate == null) {
            commissionDate = LocalDate.now();
        }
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
    
    public UUID getUserId() {
        return userId;
    }
    
    public void setUserId(UUID userId) {
        this.userId = userId;
    }
    
    public UUID getCommissionPlanId() {
        return commissionPlanId;
    }
    
    public void setCommissionPlanId(UUID commissionPlanId) {
        this.commissionPlanId = commissionPlanId;
    }
    
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public UUID getEntityId() {
        return entityId;
    }
    
    public void setEntityId(UUID entityId) {
        this.entityId = entityId;
    }
    
    public String getEntityNumber() {
        return entityNumber;
    }
    
    public void setEntityNumber(String entityNumber) {
        this.entityNumber = entityNumber;
    }
    
    public BigDecimal getBaseAmount() {
        return baseAmount;
    }
    
    public void setBaseAmount(BigDecimal baseAmount) {
        this.baseAmount = baseAmount;
    }
    
    public BigDecimal getCommissionRate() {
        return commissionRate;
    }
    
    public void setCommissionRate(BigDecimal commissionRate) {
        this.commissionRate = commissionRate;
    }
    
    public BigDecimal getCommissionAmount() {
        return commissionAmount;
    }
    
    public void setCommissionAmount(BigDecimal commissionAmount) {
        this.commissionAmount = commissionAmount;
    }
    
    public Integer getTierNumber() {
        return tierNumber;
    }
    
    public void setTierNumber(Integer tierNumber) {
        this.tierNumber = tierNumber;
    }
    
    public LocalDate getCommissionDate() {
        return commissionDate;
    }
    
    public void setCommissionDate(LocalDate commissionDate) {
        this.commissionDate = commissionDate;
    }
    
    public String getPeriod() {
        return period;
    }
    
    public void setPeriod(String period) {
        this.period = period;
    }
    
    public LocalDate getPeriodStartDate() {
        return periodStartDate;
    }
    
    public void setPeriodStartDate(LocalDate periodStartDate) {
        this.periodStartDate = periodStartDate;
    }
    
    public LocalDate getPeriodEndDate() {
        return periodEndDate;
    }
    
    public void setPeriodEndDate(LocalDate periodEndDate) {
        this.periodEndDate = periodEndDate;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public LocalDate getPaymentDate() {
        return paymentDate;
    }
    
    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }
    
    public String getPaymentReference() {
        return paymentReference;
    }
    
    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }
    
    public UUID getAccountId() {
        return accountId;
    }
    
    public void setAccountId(UUID accountId) {
        this.accountId = accountId;
    }
    
    public UUID getOpportunityId() {
        return opportunityId;
    }
    
    public void setOpportunityId(UUID opportunityId) {
        this.opportunityId = opportunityId;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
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
    
    public UUID getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(UUID createdBy) {
        this.createdBy = createdBy;
    }
    
    public UUID getUpdatedBy() {
        return updatedBy;
    }
    
    public void setUpdatedBy(UUID updatedBy) {
        this.updatedBy = updatedBy;
    }
    
    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }
    
    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
}

