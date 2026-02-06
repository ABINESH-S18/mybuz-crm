package com.mybuz.revenuerecognition.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class RevenueSummaryDTO {
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal totalRecognized;
    private BigDecimal totalDeferred;
    private BigDecimal totalRevenue;
    private Integer scheduleCount;
    private List<RevenueBreakdownDTO> breakdown;
    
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
    
    public BigDecimal getTotalRecognized() {
        return totalRecognized;
    }
    
    public void setTotalRecognized(BigDecimal totalRecognized) {
        this.totalRecognized = totalRecognized;
    }
    
    public BigDecimal getTotalDeferred() {
        return totalDeferred;
    }
    
    public void setTotalDeferred(BigDecimal totalDeferred) {
        this.totalDeferred = totalDeferred;
    }
    
    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }
    
    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
    
    public Integer getScheduleCount() {
        return scheduleCount;
    }
    
    public void setScheduleCount(Integer scheduleCount) {
        this.scheduleCount = scheduleCount;
    }
    
    public List<RevenueBreakdownDTO> getBreakdown() {
        return breakdown;
    }
    
    public void setBreakdown(List<RevenueBreakdownDTO> breakdown) {
        this.breakdown = breakdown;
    }
}

