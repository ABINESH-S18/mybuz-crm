package com.mybuz.relationships.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "relationships", indexes = {
    @Index(name = "idx_relationships_source", columnList = "source_entity_type, source_entity_id"),
    @Index(name = "idx_relationships_target", columnList = "target_entity_type, target_entity_id"),
    @Index(name = "idx_relationships_type", columnList = "relationship_type"),
    @Index(name = "idx_relationships_unique", columnList = "source_entity_type, source_entity_id, target_entity_type, target_entity_id, relationship_type", unique = true)
})
public class Relationship {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Column(name = "source_entity_type", nullable = false, length = 100)
    private String sourceEntityType;
    
    @NotBlank
    @Column(name = "source_entity_id", nullable = false, length = 255)
    private String sourceEntityId;
    
    @Column(name = "source_entity_name", length = 500)
    private String sourceEntityName; // Cached name for quick display
    
    @NotBlank
    @Column(name = "target_entity_type", nullable = false, length = 100)
    private String targetEntityType;
    
    @NotBlank
    @Column(name = "target_entity_id", nullable = false, length = 255)
    private String targetEntityId;
    
    @Column(name = "target_entity_name", length = 500)
    private String targetEntityName; // Cached name for quick display
    
    @NotBlank
    @Column(name = "relationship_type", nullable = false, length = 100)
    private String relationshipType; // e.g., "parent", "child", "related", "partner", "competitor"
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "strength", length = 50)
    @Enumerated(EnumType.STRING)
    private RelationshipStrength strength = RelationshipStrength.MEDIUM;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "is_bidirectional", nullable = false)
    private Boolean isBidirectional = false; // If true, creates reverse relationship
    
    @Column(name = "start_date")
    private LocalDateTime startDate;
    
    @Column(name = "end_date")
    private LocalDateTime endDate;
    
    @Column(name = "created_by", nullable = false, length = 255)
    private String createdBy;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (startDate == null) {
            startDate = LocalDateTime.now();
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
    
    public String getSourceEntityType() {
        return sourceEntityType;
    }
    
    public void setSourceEntityType(String sourceEntityType) {
        this.sourceEntityType = sourceEntityType;
    }
    
    public String getSourceEntityId() {
        return sourceEntityId;
    }
    
    public void setSourceEntityId(String sourceEntityId) {
        this.sourceEntityId = sourceEntityId;
    }
    
    public String getSourceEntityName() {
        return sourceEntityName;
    }
    
    public void setSourceEntityName(String sourceEntityName) {
        this.sourceEntityName = sourceEntityName;
    }
    
    public String getTargetEntityType() {
        return targetEntityType;
    }
    
    public void setTargetEntityType(String targetEntityType) {
        this.targetEntityType = targetEntityType;
    }
    
    public String getTargetEntityId() {
        return targetEntityId;
    }
    
    public void setTargetEntityId(String targetEntityId) {
        this.targetEntityId = targetEntityId;
    }
    
    public String getTargetEntityName() {
        return targetEntityName;
    }
    
    public void setTargetEntityName(String targetEntityName) {
        this.targetEntityName = targetEntityName;
    }
    
    public String getRelationshipType() {
        return relationshipType;
    }
    
    public void setRelationshipType(String relationshipType) {
        this.relationshipType = relationshipType;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public RelationshipStrength getStrength() {
        return strength;
    }
    
    public void setStrength(RelationshipStrength strength) {
        this.strength = strength;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public Boolean getIsBidirectional() {
        return isBidirectional;
    }
    
    public void setIsBidirectional(Boolean isBidirectional) {
        this.isBidirectional = isBidirectional;
    }
    
    public LocalDateTime getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }
    
    public LocalDateTime getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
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
    
    public enum RelationshipStrength {
        WEAK, MEDIUM, STRONG
    }
}

