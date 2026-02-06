package com.mybuz.commission.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.GenericGenerator;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "commission_tiers")
public class CommissionTier {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commission_plan_id", nullable = false)
    private CommissionPlan commissionPlan;
    
    @Column(name = "tier_number", nullable = false)
    private Integer tierNumber;
    
    @Column(name = "min_amount", precision = 18, scale = 2)
    private BigDecimal minAmount;
    
    @Column(name = "max_amount", precision = 18, scale = 2)
    private BigDecimal maxAmount;
    
    @NotNull
    @Column(name = "commission_rate", precision = 5, scale = 2, nullable = false)
    private BigDecimal commissionRate; // Percentage
    
    @Column(name = "fixed_commission", precision = 18, scale = 2)
    private BigDecimal fixedCommission;
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public CommissionPlan getCommissionPlan() {
        return commissionPlan;
    }
    
    public void setCommissionPlan(CommissionPlan commissionPlan) {
        this.commissionPlan = commissionPlan;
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
    
    public BigDecimal getMaxAmountOrNull() {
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

