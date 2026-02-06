package com.mybuz.commission.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.GenericGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "commission_plans")
public class CommissionPlan {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Column(name = "name", nullable = false, length = 255)
    private String name;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "plan_type", length = 50, nullable = false)
    private String planType; // Fixed, Percentage, Tiered, Quota-Based
    
    @Column(name = "base_commission_rate", precision = 5, scale = 2)
    private BigDecimal baseCommissionRate; // Percentage
    
    @Column(name = "fixed_amount", precision = 18, scale = 2)
    private BigDecimal fixedAmount;
    
    @Column(name = "quota_amount", precision = 18, scale = 2)
    private BigDecimal quotaAmount;
    
    @Column(name = "quota_period", length = 50)
    private String quotaPeriod; // Monthly, Quarterly, Yearly
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "valid_from")
    private java.time.LocalDate validFrom;
    
    @Column(name = "valid_to")
    private java.time.LocalDate validTo;
    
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
    
    @OneToMany(mappedBy = "commissionPlan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CommissionTier> tiers;
    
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
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getPlanType() {
        return planType;
    }
    
    public void setPlanType(String planType) {
        this.planType = planType;
    }
    
    public BigDecimal getBaseCommissionRate() {
        return baseCommissionRate;
    }
    
    public void setBaseCommissionRate(BigDecimal baseCommissionRate) {
        this.baseCommissionRate = baseCommissionRate;
    }
    
    public BigDecimal getFixedAmount() {
        return fixedAmount;
    }
    
    public void setFixedAmount(BigDecimal fixedAmount) {
        this.fixedAmount = fixedAmount;
    }
    
    public BigDecimal getQuotaAmount() {
        return quotaAmount;
    }
    
    public void setQuotaAmount(BigDecimal quotaAmount) {
        this.quotaAmount = quotaAmount;
    }
    
    public String getQuotaPeriod() {
        return quotaPeriod;
    }
    
    public void setQuotaPeriod(String quotaPeriod) {
        this.quotaPeriod = quotaPeriod;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public java.time.LocalDate getValidFrom() {
        return validFrom;
    }
    
    public void setValidFrom(java.time.LocalDate validFrom) {
        this.validFrom = validFrom;
    }
    
    public java.time.LocalDate getValidTo() {
        return validTo;
    }
    
    public void setValidTo(java.time.LocalDate validTo) {
        this.validTo = validTo;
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
    
    public List<CommissionTier> getTiers() {
        return tiers;
    }
    
    public void setTiers(List<CommissionTier> tiers) {
        this.tiers = tiers;
    }
}

