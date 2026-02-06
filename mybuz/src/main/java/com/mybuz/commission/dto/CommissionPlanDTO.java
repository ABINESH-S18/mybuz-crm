package com.mybuz.commission.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class CommissionPlanDTO {
    private String id;
    private String name;
    private String description;
    private String planType;
    private BigDecimal baseCommissionRate;
    private BigDecimal fixedAmount;
    private BigDecimal quotaAmount;
    private String quotaPeriod;
    private Boolean isActive;
    private LocalDate validFrom;
    private LocalDate validTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<CommissionTierDTO> tiers;
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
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
    
    public LocalDate getValidFrom() {
        return validFrom;
    }
    
    public void setValidFrom(LocalDate validFrom) {
        this.validFrom = validFrom;
    }
    
    public LocalDate getValidTo() {
        return validTo;
    }
    
    public void setValidTo(LocalDate validTo) {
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
    
    public List<CommissionTierDTO> getTiers() {
        return tiers;
    }
    
    public void setTiers(List<CommissionTierDTO> tiers) {
        this.tiers = tiers;
    }
}

