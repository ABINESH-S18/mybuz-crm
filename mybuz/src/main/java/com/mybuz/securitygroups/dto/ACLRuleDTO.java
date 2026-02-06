package com.mybuz.securitygroups.dto;

import com.mybuz.securitygroups.model.ACLRule;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.UUID;

public class ACLRuleDTO {
    private UUID id;
    private UUID securityGroupId;
    
    @NotBlank
    private String entityType;
    
    private String entityId;
    
    @NotBlank
    private String resourceType;
    
    private String resourceId;
    
    @NotNull
    private ACLRule.AccessLevel accessLevel;
    
    private String fieldAccess; // JSON
    private String conditions; // JSON
    private Integer priority = 0;
    private Boolean isActive = true;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public UUID getSecurityGroupId() {
        return securityGroupId;
    }
    
    public void setSecurityGroupId(UUID securityGroupId) {
        this.securityGroupId = securityGroupId;
    }
    
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public String getEntityId() {
        return entityId;
    }
    
    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }
    
    public String getResourceType() {
        return resourceType;
    }
    
    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }
    
    public String getResourceId() {
        return resourceId;
    }
    
    public void setResourceId(String resourceId) {
        this.resourceId = resourceId;
    }
    
    public ACLRule.AccessLevel getAccessLevel() {
        return accessLevel;
    }
    
    public void setAccessLevel(ACLRule.AccessLevel accessLevel) {
        this.accessLevel = accessLevel;
    }
    
    public String getFieldAccess() {
        return fieldAccess;
    }
    
    public void setFieldAccess(String fieldAccess) {
        this.fieldAccess = fieldAccess;
    }
    
    public String getConditions() {
        return conditions;
    }
    
    public void setConditions(String conditions) {
        this.conditions = conditions;
    }
    
    public Integer getPriority() {
        return priority;
    }
    
    public void setPriority(Integer priority) {
        this.priority = priority;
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
}

