package com.mybuz.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public class PaymentSummaryDTO {
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal totalPayments;
    private BigDecimal totalPending;
    private BigDecimal totalCompleted;
    private BigDecimal totalFailed;
    private BigDecimal totalRefunded;
    private Integer paymentCount;
    private Map<String, BigDecimal> paymentsByMethod;
    private Map<String, Integer> paymentsByStatus;
    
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
    
    public BigDecimal getTotalPayments() {
        return totalPayments;
    }
    
    public void setTotalPayments(BigDecimal totalPayments) {
        this.totalPayments = totalPayments;
    }
    
    public BigDecimal getTotalPending() {
        return totalPending;
    }
    
    public void setTotalPending(BigDecimal totalPending) {
        this.totalPending = totalPending;
    }
    
    public BigDecimal getTotalCompleted() {
        return totalCompleted;
    }
    
    public void setTotalCompleted(BigDecimal totalCompleted) {
        this.totalCompleted = totalCompleted;
    }
    
    public BigDecimal getTotalFailed() {
        return totalFailed;
    }
    
    public void setTotalFailed(BigDecimal totalFailed) {
        this.totalFailed = totalFailed;
    }
    
    public BigDecimal getTotalRefunded() {
        return totalRefunded;
    }
    
    public void setTotalRefunded(BigDecimal totalRefunded) {
        this.totalRefunded = totalRefunded;
    }
    
    public Integer getPaymentCount() {
        return paymentCount;
    }
    
    public void setPaymentCount(Integer paymentCount) {
        this.paymentCount = paymentCount;
    }
    
    public Map<String, BigDecimal> getPaymentsByMethod() {
        return paymentsByMethod;
    }
    
    public void setPaymentsByMethod(Map<String, BigDecimal> paymentsByMethod) {
        this.paymentsByMethod = paymentsByMethod;
    }
    
    public Map<String, Integer> getPaymentsByStatus() {
        return paymentsByStatus;
    }
    
    public void setPaymentsByStatus(Map<String, Integer> paymentsByStatus) {
        this.paymentsByStatus = paymentsByStatus;
    }
}

