package com.mybuz.commission.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public class CommissionSummaryDTO {
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal totalCommission;
    private BigDecimal totalPending;
    private BigDecimal totalApproved;
    private BigDecimal totalPaid;
    private Integer commissionCount;
    private Map<String, BigDecimal> commissionByStatus;
    private Map<String, BigDecimal> commissionByPeriod;
    
    // Getters and Setters
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public BigDecimal getTotalCommission() {
        return totalCommission;
    }
    
    public void setTotalCommission(BigDecimal totalCommission) {
        this.totalCommission = totalCommission;
    }
    
    public BigDecimal getTotalPending() {
        return totalPending;
    }
    
    public void setTotalPending(BigDecimal totalPending) {
        this.totalPending = totalPending;
    }
    
    public BigDecimal getTotalApproved() {
        return totalApproved;
    }
    
    public void setTotalApproved(BigDecimal totalApproved) {
        this.totalApproved = totalApproved;
    }
    
    public BigDecimal getTotalPaid() {
        return totalPaid;
    }
    
    public void setTotalPaid(BigDecimal totalPaid) {
        this.totalPaid = totalPaid;
    }
    
    public Integer getCommissionCount() {
        return commissionCount;
    }
    
    public void setCommissionCount(Integer commissionCount) {
        this.commissionCount = commissionCount;
    }
    
    public Map<String, BigDecimal> getCommissionByStatus() {
        return commissionByStatus;
    }
    
    public void setCommissionByStatus(Map<String, BigDecimal> commissionByStatus) {
        this.commissionByStatus = commissionByStatus;
    }
    
    public Map<String, BigDecimal> getCommissionByPeriod() {
        return commissionByPeriod;
    }
    
    public void setCommissionByPeriod(Map<String, BigDecimal> commissionByPeriod) {
        this.commissionByPeriod = commissionByPeriod;
    }
}

