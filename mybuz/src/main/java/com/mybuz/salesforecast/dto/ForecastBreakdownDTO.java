package com.mybuz.salesforecast.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ForecastBreakdownDTO {
    private LocalDate period;
    private BigDecimal amount;
    private Integer count;
    private BigDecimal averageConfidence;
    
    // Getters and Setters
    public LocalDate getPeriod() {
        return period;
    }
    
    public void setPeriod(LocalDate period) {
        this.period = period;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public Integer getCount() {
        return count;
    }
    
    public void setCount(Integer count) {
        this.count = count;
    }
    
    public BigDecimal getAverageConfidence() {
        return averageConfidence;
    }
    
    public void setAverageConfidence(BigDecimal averageConfidence) {
        this.averageConfidence = averageConfidence;
    }
}

