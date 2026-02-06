package com.mybuz.campaign.dto;

import java.time.LocalDateTime;

public class CampaignMemberDTO {
    private String id;
    private String campaignId;
    private String relatedType;
    private String relatedId;
    private String status;
    private LocalDateTime respondedDate;
    private LocalDateTime createdAt;
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getCampaignId() {
        return campaignId;
    }
    
    public void setCampaignId(String campaignId) {
        this.campaignId = campaignId;
    }
    
    public String getRelatedType() {
        return relatedType;
    }
    
    public void setRelatedType(String relatedType) {
        this.relatedType = relatedType;
    }
    
    public String getRelatedId() {
        return relatedId;
    }
    
    public void setRelatedId(String relatedId) {
        this.relatedId = relatedId;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public LocalDateTime getRespondedDate() {
        return respondedDate;
    }
    
    public void setRespondedDate(LocalDateTime respondedDate) {
        this.respondedDate = respondedDate;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

