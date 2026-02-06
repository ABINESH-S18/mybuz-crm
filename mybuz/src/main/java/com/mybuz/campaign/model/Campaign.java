package com.mybuz.campaign.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.GenericGenerator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "campaigns")
public class Campaign {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Size(max = 255)
    @Column(name = "name", nullable = false)
    private String name;
    
    @Size(max = 100)
    @Column(name = "campaign_type", length = 100)
    private String campaignType; // Email, Webinar, Trade Show, Print, Social Media, etc.
    
    @Size(max = 50)
    @Column(name = "status", length = 50, nullable = false)
    private String status; // Planning, Active, Inactive, Complete, Cancelled
    
    @Column(name = "start_date")
    private LocalDate startDate;
    
    @Column(name = "end_date")
    private LocalDate endDate;
    
    @Column(name = "expected_revenue", precision = 18, scale = 2)
    private BigDecimal expectedRevenue;
    
    @Column(name = "budgeted_cost", precision = 18, scale = 2)
    private BigDecimal budgetedCost;
    
    @Column(name = "actual_cost", precision = 18, scale = 2)
    private BigDecimal actualCost;
    
    @Column(name = "expected_response", precision = 5, scale = 2)
    private BigDecimal expectedResponse; // Percentage
    
    @Column(name = "num_sent")
    private Integer numSent = 0;
    
    @Column(name = "num_responded")
    private Integer numResponded = 0;
    
    @Column(name = "num_won")
    private Integer numWon = 0;
    
    @Column(name = "num_lost")
    private Integer numLost = 0;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "objective", columnDefinition = "TEXT")
    private String objective;
    
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;
    
    @Column(name = "currency_id")
    private UUID currencyId;
    
    @Column(name = "assigned_user_id")
    private UUID assignedUserId;
    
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
            status = "Planning";
        }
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
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getCampaignType() {
        return campaignType;
    }
    
    public void setCampaignType(String campaignType) {
        this.campaignType = campaignType;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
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
    
    public BigDecimal getExpectedRevenue() {
        return expectedRevenue;
    }
    
    public void setExpectedRevenue(BigDecimal expectedRevenue) {
        this.expectedRevenue = expectedRevenue;
    }
    
    public BigDecimal getBudgetedCost() {
        return budgetedCost;
    }
    
    public void setBudgetedCost(BigDecimal budgetedCost) {
        this.budgetedCost = budgetedCost;
    }
    
    public BigDecimal getActualCost() {
        return actualCost;
    }
    
    public void setActualCost(BigDecimal actualCost) {
        this.actualCost = actualCost;
    }
    
    public BigDecimal getExpectedResponse() {
        return expectedResponse;
    }
    
    public void setExpectedResponse(BigDecimal expectedResponse) {
        this.expectedResponse = expectedResponse;
    }
    
    public Integer getNumSent() {
        return numSent;
    }
    
    public void setNumSent(Integer numSent) {
        this.numSent = numSent;
    }
    
    public Integer getNumResponded() {
        return numResponded;
    }
    
    public void setNumResponded(Integer numResponded) {
        this.numResponded = numResponded;
    }
    
    public Integer getNumWon() {
        return numWon;
    }
    
    public void setNumWon(Integer numWon) {
        this.numWon = numWon;
    }
    
    public Integer getNumLost() {
        return numLost;
    }
    
    public void setNumLost(Integer numLost) {
        this.numLost = numLost;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getObjective() {
        return objective;
    }
    
    public void setObjective(String objective) {
        this.objective = objective;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public UUID getCurrencyId() {
        return currencyId;
    }
    
    public void setCurrencyId(UUID currencyId) {
        this.currencyId = currencyId;
    }
    
    public UUID getAssignedUserId() {
        return assignedUserId;
    }
    
    public void setAssignedUserId(UUID assignedUserId) {
        this.assignedUserId = assignedUserId;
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
}

