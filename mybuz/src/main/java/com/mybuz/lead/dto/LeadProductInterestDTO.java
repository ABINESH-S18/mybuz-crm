package com.mybuz.lead.dto;

import java.time.LocalDateTime;

public class LeadProductInterestDTO {
    private String id;
    private String leadId;
    private String productId;
    private String interestLevel; // High, Medium, Low
    private String budgetRange;
    private String purchaseTimeline; // Immediate, 1-3 months, 3-6 months, 6-12 months, Future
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
    
    public String getLeadId() {
        return leadId;
    }
    
    public void setLeadId(String leadId) {
        this.leadId = leadId;
    }
    
    public String getProductId() {
        return productId;
    }
    
    public void setProductId(String productId) {
        this.productId = productId;
    }
    
    public String getInterestLevel() {
        return interestLevel;
    }
    
    public void setInterestLevel(String interestLevel) {
        this.interestLevel = interestLevel;
    }
    
    public String getBudgetRange() {
        return budgetRange;
    }
    
    public void setBudgetRange(String budgetRange) {
        this.budgetRange = budgetRange;
    }
    
    public String getPurchaseTimeline() {
        return purchaseTimeline;
    }
    
    public void setPurchaseTimeline(String purchaseTimeline) {
        this.purchaseTimeline = purchaseTimeline;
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

