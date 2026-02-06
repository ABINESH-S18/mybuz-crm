package com.mybuz.businesshours.dto;

import java.time.LocalDateTime;

public class BusinessHoursCheckDTO {
    private LocalDateTime checkTime;
    private String entityType;
    private String entityId;
    private Boolean isBusinessHours;
    private String nextBusinessHour;
    private String reason;
    
    // Getters and Setters
    public LocalDateTime getCheckTime() {
        return checkTime;
    }
    
    public void setCheckTime(LocalDateTime checkTime) {
        this.checkTime = checkTime;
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
    
    public Boolean getIsBusinessHours() {
        return isBusinessHours;
    }
    
    public void setIsBusinessHours(Boolean isBusinessHours) {
        this.isBusinessHours = isBusinessHours;
    }
    
    public String getNextBusinessHour() {
        return nextBusinessHour;
    }
    
    public void setNextBusinessHour(String nextBusinessHour) {
        this.nextBusinessHour = nextBusinessHour;
    }
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
}

