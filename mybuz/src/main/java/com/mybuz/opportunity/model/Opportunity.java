package com.mybuz.opportunity.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.GenericGenerator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "opportunities")
public class Opportunity {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Size(max = 255)
    @Column(name = "name", nullable = false)
    private String name;
    
    @Column(name = "account_id")
    private UUID accountId;
    
    @Column(name = "contact_id")
    private UUID contactId;
    
    @NotNull
    @Column(name = "amount", precision = 18, scale = 2, nullable = false)
    private BigDecimal amount;
    
    @Column(name = "currency_id")
    private UUID currencyId;
    
    @Column(name = "date_closed")
    private LocalDate dateClosed;
    
    @NotBlank
    @Column(name = "sales_stage", nullable = false, length = 100)
    private String salesStage;
    
    @Column(name = "probability")
    private Integer probability; // 0-100
    
    @Column(name = "next_step", length = 255)
    private String nextStep;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "lead_source", length = 100)
    private String leadSource;
    
    @Column(name = "campaign_id")
    private UUID campaignId;
    
    @Column(name = "type", length = 100)
    private String type;
    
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
        if (salesStage == null) {
            salesStage = "Prospecting";
        }
        if (probability == null) {
            probability = 10;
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
    
    public UUID getAccountId() {
        return accountId;
    }
    
    public void setAccountId(UUID accountId) {
        this.accountId = accountId;
    }
    
    public UUID getContactId() {
        return contactId;
    }
    
    public void setContactId(UUID contactId) {
        this.contactId = contactId;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public UUID getCurrencyId() {
        return currencyId;
    }
    
    public void setCurrencyId(UUID currencyId) {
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
    
    public UUID getCampaignId() {
        return campaignId;
    }
    
    public void setCampaignId(UUID campaignId) {
        this.campaignId = campaignId;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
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

