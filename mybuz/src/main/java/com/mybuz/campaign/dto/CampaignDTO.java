package com.mybuz.campaign.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class CampaignDTO {
    private String id;
    private String name;
    private String campaignType;
    private String status;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal expectedRevenue;
    private BigDecimal budgetedCost;
    private BigDecimal actualCost;
    private BigDecimal expectedResponse;
    private Integer numSent;
    private Integer numResponded;
    private Integer numWon;
    private Integer numLost;
    private String description;
    private String objective;
    private String content;
    private String currencyId;
    private String assignedUserId;
    private List<CampaignMemberDTO> members;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Calculated fields
    private BigDecimal responseRate;
    private BigDecimal winRate;
    private BigDecimal roi;
    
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
    
    public String getCurrencyId() {
        return currencyId;
    }
    
    public void setCurrencyId(String currencyId) {
        this.currencyId = currencyId;
    }
    
    public String getAssignedUserId() {
        return assignedUserId;
    }
    
    public void setAssignedUserId(String assignedUserId) {
        this.assignedUserId = assignedUserId;
    }
    
    public List<CampaignMemberDTO> getMembers() {
        return members;
    }
    
    public void setMembers(List<CampaignMemberDTO> members) {
        this.members = members;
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
    
    public BigDecimal getResponseRate() {
        return responseRate;
    }
    
    public void setResponseRate(BigDecimal responseRate) {
        this.responseRate = responseRate;
    }
    
    public BigDecimal getWinRate() {
        return winRate;
    }
    
    public void setWinRate(BigDecimal winRate) {
        this.winRate = winRate;
    }
    
    public BigDecimal getRoi() {
        return roi;
    }
    
    public void setRoi(BigDecimal roi) {
        this.roi = roi;
    }
}

