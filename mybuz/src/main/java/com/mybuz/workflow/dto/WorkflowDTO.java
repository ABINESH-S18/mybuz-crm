package com.mybuz.workflow.dto;

import java.time.LocalDateTime;
import java.util.List;

public class WorkflowDTO {
    private String id;
    private String name;
    private String description;
    private String entityType;
    private String triggerType;
    private String triggerField;
    private String triggerValue;
    private String status;
    private Boolean isActive;
    private Integer executionCount;
    private LocalDateTime lastExecutedAt;
    private List<WorkflowRuleDTO> rules;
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
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public String getTriggerType() {
        return triggerType;
    }
    
    public void setTriggerType(String triggerType) {
        this.triggerType = triggerType;
    }
    
    public String getTriggerField() {
        return triggerField;
    }
    
    public void setTriggerField(String triggerField) {
        this.triggerField = triggerField;
    }
    
    public String getTriggerValue() {
        return triggerValue;
    }
    
    public void setTriggerValue(String triggerValue) {
        this.triggerValue = triggerValue;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public Integer getExecutionCount() {
        return executionCount;
    }
    
    public void setExecutionCount(Integer executionCount) {
        this.executionCount = executionCount;
    }
    
    public LocalDateTime getLastExecutedAt() {
        return lastExecutedAt;
    }
    
    public void setLastExecutedAt(LocalDateTime lastExecutedAt) {
        this.lastExecutedAt = lastExecutedAt;
    }
    
    public List<WorkflowRuleDTO> getRules() {
        return rules;
    }
    
    public void setRules(List<WorkflowRuleDTO> rules) {
        this.rules = rules;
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

