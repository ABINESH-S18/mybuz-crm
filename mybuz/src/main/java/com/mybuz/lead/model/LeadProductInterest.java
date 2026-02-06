package com.mybuz.lead.model;

import jakarta.persistence.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "lead_product_interests")
public class LeadProductInterest {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @Column(name = "lead_id", nullable = false)
    private UUID leadId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lead_id", insertable = false, updatable = false)
    private Lead lead;
    
    @Column(name = "product_id", nullable = false)
    private UUID productId;
    
    @Column(name = "interest_level", length = 50)
    private String interestLevel; // High, Medium, Low
    
    @Column(name = "budget_range", length = 100)
    private String budgetRange; // Product-specific budget
    
    @Column(name = "purchase_timeline", length = 100)
    private String purchaseTimeline; // Immediate, 1-3 months, 3-6 months, 6-12 months, Future
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes; // Product-specific notes
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public UUID getLeadId() {
        return leadId;
    }
    
    public void setLeadId(UUID leadId) {
        this.leadId = leadId;
    }
    
    public Lead getLead() {
        return lead;
    }
    
    public void setLead(Lead lead) {
        this.lead = lead;
    }
    
    public UUID getProductId() {
        return productId;
    }
    
    public void setProductId(UUID productId) {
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

