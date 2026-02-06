package com.mybuz.salesforecast.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class SalesForecastDTO {
    private String id;
    private String forecastPeriod;
    private LocalDate forecastDate;
    private String forecastType;
    private String userId;
    private String territoryId;
    private String accountId;
    private String productId;
    private BigDecimal pessimisticAmount;
    private BigDecimal mostLikelyAmount;
    private BigDecimal optimisticAmount;
    private BigDecimal weightedAmount;
    private BigDecimal confidenceLevel;
    private BigDecimal probability;
    private BigDecimal actualAmount;
    private BigDecimal variance;
    private BigDecimal variancePercent;
    private String status;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getForecastPeriod() {
        return forecastPeriod;
    }
    
    public void setForecastPeriod(String forecastPeriod) {
        this.forecastPeriod = forecastPeriod;
    }
    
    public LocalDate getForecastDate() {
        return forecastDate;
    }
    
    public void setForecastDate(LocalDate forecastDate) {
        this.forecastDate = forecastDate;
    }
    
    public String getForecastType() {
        return forecastType;
    }
    
    public void setForecastType(String forecastType) {
        this.forecastType = forecastType;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getTerritoryId() {
        return territoryId;
    }
    
    public void setTerritoryId(String territoryId) {
        this.territoryId = territoryId;
    }
    
    public String getAccountId() {
        return accountId;
    }
    
    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }
    
    public String getProductId() {
        return productId;
    }
    
    public void setProductId(String productId) {
        this.productId = productId;
    }
    
    public BigDecimal getPessimisticAmount() {
        return pessimisticAmount;
    }
    
    public void setPessimisticAmount(BigDecimal pessimisticAmount) {
        this.pessimisticAmount = pessimisticAmount;
    }
    
    public BigDecimal getMostLikelyAmount() {
        return mostLikelyAmount;
    }
    
    public void setMostLikelyAmount(BigDecimal mostLikelyAmount) {
        this.mostLikelyAmount = mostLikelyAmount;
    }
    
    public BigDecimal getOptimisticAmount() {
        return optimisticAmount;
    }
    
    public void setOptimisticAmount(BigDecimal optimisticAmount) {
        this.optimisticAmount = optimisticAmount;
    }
    
    public BigDecimal getWeightedAmount() {
        return weightedAmount;
    }
    
    public void setWeightedAmount(BigDecimal weightedAmount) {
        this.weightedAmount = weightedAmount;
    }
    
    public BigDecimal getConfidenceLevel() {
        return confidenceLevel;
    }
    
    public void setConfidenceLevel(BigDecimal confidenceLevel) {
        this.confidenceLevel = confidenceLevel;
    }
    
    public BigDecimal getProbability() {
        return probability;
    }
    
    public void setProbability(BigDecimal probability) {
        this.probability = probability;
    }
    
    public BigDecimal getActualAmount() {
        return actualAmount;
    }
    
    public void setActualAmount(BigDecimal actualAmount) {
        this.actualAmount = actualAmount;
    }
    
    public BigDecimal getVariance() {
        return variance;
    }
    
    public void setVariance(BigDecimal variance) {
        this.variance = variance;
    }
    
    public BigDecimal getVariancePercent() {
        return variancePercent;
    }
    
    public void setVariancePercent(BigDecimal variancePercent) {
        this.variancePercent = variancePercent;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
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
}

