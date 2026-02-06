package com.mybuz.salesforecast.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.GenericGenerator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "sales_forecasts")
public class SalesForecast {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotNull
    @Column(name = "forecast_period", length = 50, nullable = false)
    private String forecastPeriod; // Monthly, Quarterly, Yearly
    
    @NotNull
    @Column(name = "forecast_date", nullable = false)
    private LocalDate forecastDate;
    
    @Column(name = "forecast_type", length = 50)
    private String forecastType; // Opportunity-Based, Historical, Pipeline, Custom
    
    @Column(name = "user_id")
    private UUID userId; // User-specific forecast
    
    @Column(name = "territory_id")
    private UUID territoryId; // Territory-specific forecast
    
    @Column(name = "account_id")
    private UUID accountId; // Account-specific forecast
    
    @Column(name = "product_id")
    private UUID productId; // Product-specific forecast
    
    @Column(name = "pessimistic_amount", precision = 18, scale = 2)
    private BigDecimal pessimisticAmount;
    
    @Column(name = "most_likely_amount", precision = 18, scale = 2, nullable = false)
    private BigDecimal mostLikelyAmount;
    
    @Column(name = "optimistic_amount", precision = 18, scale = 2)
    private BigDecimal optimisticAmount;
    
    @Column(name = "weighted_amount", precision = 18, scale = 2)
    private BigDecimal weightedAmount;
    
    @Column(name = "confidence_level", precision = 5, scale = 2)
    private BigDecimal confidenceLevel; // 0-100
    
    @Column(name = "probability", precision = 5, scale = 2)
    private BigDecimal probability; // 0-100
    
    @Column(name = "actual_amount", precision = 18, scale = 2)
    private BigDecimal actualAmount; // For comparison after period ends
    
    @Column(name = "variance", precision = 18, scale = 2)
    private BigDecimal variance; // Difference between forecast and actual
    
    @Column(name = "variance_percent", precision = 5, scale = 2)
    private BigDecimal variancePercent;
    
    @Column(name = "status", length = 50)
    private String status; // Draft, Submitted, Approved, Closed
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "created_by")
    private UUID createdBy;
    
    @Column(name = "updated_by")
    private UUID updatedBy;
    
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "Draft";
        }
        calculateWeightedAmount();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        calculateWeightedAmount();
    }
    
    private void calculateWeightedAmount() {
        if (pessimisticAmount != null && mostLikelyAmount != null && optimisticAmount != null) {
            // Weighted average: (Pessimistic * 0.2) + (Most Likely * 0.6) + (Optimistic * 0.2)
            BigDecimal weighted = pessimisticAmount.multiply(BigDecimal.valueOf(0.2))
                    .add(mostLikelyAmount.multiply(BigDecimal.valueOf(0.6)))
                    .add(optimisticAmount.multiply(BigDecimal.valueOf(0.2)));
            this.weightedAmount = weighted;
        } else if (mostLikelyAmount != null) {
            this.weightedAmount = mostLikelyAmount;
        }
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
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
    
    public UUID getUserId() {
        return userId;
    }
    
    public void setUserId(UUID userId) {
        this.userId = userId;
    }
    
    public UUID getTerritoryId() {
        return territoryId;
    }
    
    public void setTerritoryId(UUID territoryId) {
        this.territoryId = territoryId;
    }
    
    public UUID getAccountId() {
        return accountId;
    }
    
    public void setAccountId(UUID accountId) {
        this.accountId = accountId;
    }
    
    public UUID getProductId() {
        return productId;
    }
    
    public void setProductId(UUID productId) {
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
        calculateVariance();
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
    
    public UUID getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(UUID createdBy) {
        this.createdBy = createdBy;
    }
    
    public UUID getUpdatedBy() {
        return updatedBy;
    }
    
    public void setUpdatedBy(UUID updatedBy) {
        this.updatedBy = updatedBy;
    }
    
    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }
    
    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
    
    private void calculateVariance() {
        if (actualAmount != null && weightedAmount != null) {
            variance = actualAmount.subtract(weightedAmount);
            if (weightedAmount.compareTo(BigDecimal.ZERO) != 0) {
                variancePercent = variance.divide(weightedAmount, 4, java.math.RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
            }
        }
    }
}

