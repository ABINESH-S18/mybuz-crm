package com.mybuz.salesforecast.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ForecastSummaryDTO {
    private LocalDate startDate;
    private LocalDate endDate;
    private String period;
    private BigDecimal totalForecast;
    private BigDecimal totalPessimistic;
    private BigDecimal totalMostLikely;
    private BigDecimal totalOptimistic;
    private BigDecimal totalWeighted;
    private BigDecimal averageConfidence;
    private Integer forecastCount;
    private List<ForecastBreakdownDTO> breakdown;
    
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
    
    public String getPeriod() {
        return period;
    }
    
    public void setPeriod(String period) {
        this.period = period;
    }
    
    public BigDecimal getTotalForecast() {
        return totalForecast;
    }
    
    public void setTotalForecast(BigDecimal totalForecast) {
        this.totalForecast = totalForecast;
    }
    
    public BigDecimal getTotalPessimistic() {
        return totalPessimistic;
    }
    
    public void setTotalPessimistic(BigDecimal totalPessimistic) {
        this.totalPessimistic = totalPessimistic;
    }
    
    public BigDecimal getTotalMostLikely() {
        return totalMostLikely;
    }
    
    public void setTotalMostLikely(BigDecimal totalMostLikely) {
        this.totalMostLikely = totalMostLikely;
    }
    
    public BigDecimal getTotalOptimistic() {
        return totalOptimistic;
    }
    
    public void setTotalOptimistic(BigDecimal totalOptimistic) {
        this.totalOptimistic = totalOptimistic;
    }
    
    public BigDecimal getTotalWeighted() {
        return totalWeighted;
    }
    
    public void setTotalWeighted(BigDecimal totalWeighted) {
        this.totalWeighted = totalWeighted;
    }
    
    public BigDecimal getAverageConfidence() {
        return averageConfidence;
    }
    
    public void setAverageConfidence(BigDecimal averageConfidence) {
        this.averageConfidence = averageConfidence;
    }
    
    public Integer getForecastCount() {
        return forecastCount;
    }
    
    public void setForecastCount(Integer forecastCount) {
        this.forecastCount = forecastCount;
    }
    
    public List<ForecastBreakdownDTO> getBreakdown() {
        return breakdown;
    }
    
    public void setBreakdown(List<ForecastBreakdownDTO> breakdown) {
        this.breakdown = breakdown;
    }
}

