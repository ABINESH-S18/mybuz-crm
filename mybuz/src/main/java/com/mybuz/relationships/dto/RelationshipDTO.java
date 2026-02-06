package com.mybuz.relationships.dto;

import com.mybuz.relationships.model.Relationship;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.UUID;

public class RelationshipDTO {
    private UUID id;
    
    @NotBlank
    private String sourceEntityType;
    
    @NotBlank
    private String sourceEntityId;
    
    private String sourceEntityName;
    
    @NotBlank
    private String targetEntityType;
    
    @NotBlank
    private String targetEntityId;
    
    private String targetEntityName;
    
    @NotBlank
    private String relationshipType;
    
    private String description;
    private Relationship.RelationshipStrength strength;
    private Boolean isActive;
    private Boolean isBidirectional;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Transient fields
    private Object sourceEntity; // Full entity data if needed
    private Object targetEntity; // Full entity data if needed
    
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
    
    public Relationship.RelationshipStrength getStrength() {
        return strength;
    }
    
    public void setStrength(Relationship.RelationshipStrength strength) {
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
    
    public Object getSourceEntity() {
        return sourceEntity;
    }
    
    public void setSourceEntity(Object sourceEntity) {
        this.sourceEntity = sourceEntity;
    }
    
    public Object getTargetEntity() {
        return targetEntity;
    }
    
    public void setTargetEntity(Object targetEntity) {
        this.targetEntity = targetEntity;
    }
}

