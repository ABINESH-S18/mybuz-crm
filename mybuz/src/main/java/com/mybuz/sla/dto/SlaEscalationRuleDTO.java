package com.mybuz.sla.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class SlaEscalationRuleDTO {
    private String id;
    private Integer escalationLevel;
    private Integer triggerTimeMinutes;
    private String escalationType;
    private String escalateToUserId;
    private String escalateToRole;
    private String notificationTemplate;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public Integer getEscalationLevel() {
        return escalationLevel;
    }
    
    public void setEscalationLevel(Integer escalationLevel) {
        this.escalationLevel = escalationLevel;
    }
    
    public Integer getTriggerTimeMinutes() {
        return triggerTimeMinutes;
    }
    
    public void setTriggerTimeMinutes(Integer triggerTimeMinutes) {
        this.triggerTimeMinutes = triggerTimeMinutes;
    }
    
    public String getEscalationType() {
        return escalationType;
    }
    
    public void setEscalationType(String escalationType) {
        this.escalationType = escalationType;
    }
    
    public String getEscalateToUserId() {
        return escalateToUserId;
    }
    
    public void setEscalateToUserId(String escalateToUserId) {
        this.escalateToUserId = escalateToUserId;
    }
    
    public String getEscalateToRole() {
        return escalateToRole;
    }
    
    public void setEscalateToRole(String escalateToRole) {
        this.escalateToRole = escalateToRole;
    }
    
    public String getNotificationTemplate() {
        return notificationTemplate;
    }
    
    public void setNotificationTemplate(String notificationTemplate) {
        this.notificationTemplate = notificationTemplate;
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

