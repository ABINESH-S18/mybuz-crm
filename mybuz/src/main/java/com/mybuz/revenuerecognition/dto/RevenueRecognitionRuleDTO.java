package com.mybuz.revenuerecognition.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class RevenueRecognitionRuleDTO {
    private String id;
    private String name;
    private String description;
    private String recognitionType;
    private String entityType;
    private String productCategory;
    private Integer recognitionPeriodMonths;
    private BigDecimal recognitionPercentage;
    private Integer milestoneCount;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getRecognitionType() {
        return recognitionType;
    }
    
    public void setRecognitionType(String recognitionType) {
        this.recognitionType = recognitionType;
    }
    
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public String getProductCategory() {
        return productCategory;
    }
    
    public void setProductCategory(String productCategory) {
        this.productCategory = productCategory;
    }
    
    public Integer getRecognitionPeriodMonths() {
        return recognitionPeriodMonths;
    }
    
    public void setRecognitionPeriodMonths(Integer recognitionPeriodMonths) {
        this.recognitionPeriodMonths = recognitionPeriodMonths;
    }
    
    public BigDecimal getRecognitionPercentage() {
        return recognitionPercentage;
    }
    
    public void setRecognitionPercentage(BigDecimal recognitionPercentage) {
        this.recognitionPercentage = recognitionPercentage;
    }
    
    public Integer getMilestoneCount() {
        return milestoneCount;
    }
    
    public void setMilestoneCount(Integer milestoneCount) {
        this.milestoneCount = milestoneCount;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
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

