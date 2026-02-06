package com.mybuz.sla.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class SlaDefinitionDTO {
    private String id;
    private String name;
    private String description;
    private String entityType;
    private String priority;
    private String caseType;
    private Integer firstResponseTimeMinutes;
    private Integer resolutionTimeMinutes;
    private Boolean businessHoursOnly;
    private String timezone;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<SlaEscalationRuleDTO> escalationRules;
    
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
    
    public String getPriority() {
        return priority;
    }
    
    public void setPriority(String priority) {
        this.priority = priority;
    }
    
    public String getCaseType() {
        return caseType;
    }
    
    public void setCaseType(String caseType) {
        this.caseType = caseType;
    }
    
    public Integer getFirstResponseTimeMinutes() {
        return firstResponseTimeMinutes;
    }
    
    public void setFirstResponseTimeMinutes(Integer firstResponseTimeMinutes) {
        this.firstResponseTimeMinutes = firstResponseTimeMinutes;
    }
    
    public Integer getResolutionTimeMinutes() {
        return resolutionTimeMinutes;
    }
    
    public void setResolutionTimeMinutes(Integer resolutionTimeMinutes) {
        this.resolutionTimeMinutes = resolutionTimeMinutes;
    }
    
    public Boolean getBusinessHoursOnly() {
        return businessHoursOnly;
    }
    
    public void setBusinessHoursOnly(Boolean businessHoursOnly) {
        this.businessHoursOnly = businessHoursOnly;
    }
    
    public String getTimezone() {
        return timezone;
    }
    
    public void setTimezone(String timezone) {
        this.timezone = timezone;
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
    
    public List<SlaEscalationRuleDTO> getEscalationRules() {
        return escalationRules;
    }
    
    public void setEscalationRules(List<SlaEscalationRuleDTO> escalationRules) {
        this.escalationRules = escalationRules;
    }
}

