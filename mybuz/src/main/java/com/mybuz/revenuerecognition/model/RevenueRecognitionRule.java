package com.mybuz.revenuerecognition.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "revenue_recognition_rules")
public class RevenueRecognitionRule {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Column(name = "name", nullable = false, length = 255)
    private String name;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "recognition_type", length = 50, nullable = false)
    private String recognitionType; // Immediate, Time-Based, Milestone-Based, Percentage-Based
    
    @Column(name = "entity_type", length = 50, nullable = false)
    private String entityType; // Invoice, Order, Contract
    
    @Column(name = "product_category", length = 100)
    private String productCategory;
    
    @Column(name = "recognition_period_months")
    private Integer recognitionPeriodMonths; // For time-based recognition
    
    @Column(name = "recognition_percentage", precision = 5, scale = 2)
    private java.math.BigDecimal recognitionPercentage; // For percentage-based
    
    @Column(name = "milestone_count")
    private Integer milestoneCount; // For milestone-based
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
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
    
    @OneToMany(mappedBy = "recognitionRule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RevenueRecognitionSchedule> schedules;
    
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
    
    public java.math.BigDecimal getRecognitionPercentage() {
        return recognitionPercentage;
    }
    
    public void setRecognitionPercentage(java.math.BigDecimal recognitionPercentage) {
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
    
    public List<RevenueRecognitionSchedule> getSchedules() {
        return schedules;
    }
    
    public void setSchedules(List<RevenueRecognitionSchedule> schedules) {
        this.schedules = schedules;
    }
}

