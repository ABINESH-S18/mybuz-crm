package com.mybuz.campaign.model;

import jakarta.persistence.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "campaign_members", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"campaign_id", "related_type", "related_id"})
})
public class CampaignMember {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @Column(name = "campaign_id", nullable = false)
    private UUID campaignId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", insertable = false, updatable = false)
    private Campaign campaign;
    
    @Column(name = "related_type", length = 50, nullable = false)
    private String relatedType; // Contact, Lead, Account
    
    @Column(name = "related_id", nullable = false)
    private UUID relatedId;
    
    @Column(name = "status", length = 50)
    private String status; // Sent, Responded, Opted Out, Bounced
    
    @Column(name = "responded_date")
    private LocalDateTime respondedDate;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "Sent";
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
    
    public UUID getCampaignId() {
        return campaignId;
    }
    
    public void setCampaignId(UUID campaignId) {
        this.campaignId = campaignId;
    }
    
    public Campaign getCampaign() {
        return campaign;
    }
    
    public void setCampaign(Campaign campaign) {
        this.campaign = campaign;
    }
    
    public String getRelatedType() {
        return relatedType;
    }
    
    public void setRelatedType(String relatedType) {
        this.relatedType = relatedType;
    }
    
    public UUID getRelatedId() {
        return relatedId;
    }
    
    public void setRelatedId(UUID relatedId) {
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
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

