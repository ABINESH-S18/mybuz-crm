package com.mybuz.opportunity.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class OpportunityDTO {
    private String id;
    private String name;
    private String accountId;
    private String contactId;
    private BigDecimal amount;
    private String currencyId;
    private LocalDate dateClosed;
    private String salesStage;
    private Integer probability;
    private String nextStep;
    private String description;
    private String leadSource;
    private String campaignId;
    private String type;
    private String assignedUserId;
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
    
    public String getAccountId() {
        return accountId;
    }
    
    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }
    
    public String getContactId() {
        return contactId;
    }
    
    public void setContactId(String contactId) {
        this.contactId = contactId;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public String getCurrencyId() {
        return currencyId;
    }
    
    public void setCurrencyId(String currencyId) {
        this.currencyId = currencyId;
    }
    
    public LocalDate getDateClosed() {
        return dateClosed;
    }
    
    public void setDateClosed(LocalDate dateClosed) {
        this.dateClosed = dateClosed;
    }
    
    public String getSalesStage() {
        return salesStage;
    }
    
    public void setSalesStage(String salesStage) {
        this.salesStage = salesStage;
    }
    
    public Integer getProbability() {
        return probability;
    }
    
    public void setProbability(Integer probability) {
        this.probability = probability;
    }
    
    public String getNextStep() {
        return nextStep;
    }
    
    public void setNextStep(String nextStep) {
        this.nextStep = nextStep;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getLeadSource() {
        return leadSource;
    }
    
    public void setLeadSource(String leadSource) {
        this.leadSource = leadSource;
    }
    
    public String getCampaignId() {
        return campaignId;
    }
    
    public void setCampaignId(String campaignId) {
        this.campaignId = campaignId;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getAssignedUserId() {
        return assignedUserId;
    }
    
    public void setAssignedUserId(String assignedUserId) {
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
}

