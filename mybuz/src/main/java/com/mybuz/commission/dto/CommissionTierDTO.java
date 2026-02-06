package com.mybuz.commission.dto;

import java.math.BigDecimal;

public class CommissionTierDTO {
    private String id;
    private String commissionPlanId;
    private Integer tierNumber;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private BigDecimal commissionRate;
    private BigDecimal fixedCommission;
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getCommissionPlanId() {
        return commissionPlanId;
    }
    
    public void setCommissionPlanId(String commissionPlanId) {
        this.commissionPlanId = commissionPlanId;
    }
    
    public Integer getTierNumber() {
        return tierNumber;
    }
    
    public void setTierNumber(Integer tierNumber) {
        this.tierNumber = tierNumber;
    }
    
    public BigDecimal getMinAmount() {
        return minAmount;
    }
    
    public void setMinAmount(BigDecimal minAmount) {
        this.minAmount = minAmount;
    }
    
    public BigDecimal getMaxAmount() {
        return maxAmount;
    }
    
    public void setMaxAmount(BigDecimal maxAmount) {
        this.maxAmount = maxAmount;
    }
    
    public BigDecimal getCommissionRate() {
        return commissionRate;
    }
    
    public void setCommissionRate(BigDecimal commissionRate) {
        this.commissionRate = commissionRate;
    }
    
    public BigDecimal getFixedCommission() {
        return fixedCommission;
    }
    
    public void setFixedCommission(BigDecimal fixedCommission) {
        this.fixedCommission = fixedCommission;
    }
}

