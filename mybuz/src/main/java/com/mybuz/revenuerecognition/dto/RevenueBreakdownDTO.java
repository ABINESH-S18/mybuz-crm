package com.mybuz.revenuerecognition.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RevenueBreakdownDTO {
    private LocalDate period;
    private BigDecimal recognizedAmount;
    private BigDecimal deferredAmount;
    private Integer scheduleCount;
    
    // Getters and Setters
    public LocalDate getPeriod() {
        return period;
    }
    
    public void setPeriod(LocalDate period) {
        this.period = period;
    }
    
    public BigDecimal getRecognizedAmount() {
        return recognizedAmount;
    }
    
    public void setRecognizedAmount(BigDecimal recognizedAmount) {
        this.recognizedAmount = recognizedAmount;
    }
    
    public BigDecimal getDeferredAmount() {
        return deferredAmount;
    }
    
    public void setDeferredAmount(BigDecimal deferredAmount) {
        this.deferredAmount = deferredAmount;
    }
    
    public Integer getScheduleCount() {
        return scheduleCount;
    }
    
    public void setScheduleCount(Integer scheduleCount) {
        this.scheduleCount = scheduleCount;
    }
}

