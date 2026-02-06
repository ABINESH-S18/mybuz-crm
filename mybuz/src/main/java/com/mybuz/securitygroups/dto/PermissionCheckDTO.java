package com.mybuz.securitygroups.dto;

import com.mybuz.securitygroups.model.ACLRule;

public class PermissionCheckDTO {
    private String userId;
    private String entityType;
    private String entityId;
    private String resourceType;
    private String resourceId;
    private ACLRule.AccessLevel requestedAccess;
    private Boolean hasPermission;
    private String reason;
    private ACLRuleDTO appliedRule;
    
    // Getters and Setters
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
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
    
    public ACLRule.AccessLevel getRequestedAccess() {
        return requestedAccess;
    }
    
    public void setRequestedAccess(ACLRule.AccessLevel requestedAccess) {
        this.requestedAccess = requestedAccess;
    }
    
    public Boolean getHasPermission() {
        return hasPermission;
    }
    
    public void setHasPermission(Boolean hasPermission) {
        this.hasPermission = hasPermission;
    }
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
    
    public ACLRuleDTO getAppliedRule() {
        return appliedRule;
    }
    
    public void setAppliedRule(ACLRuleDTO appliedRule) {
        this.appliedRule = appliedRule;
    }
}

