package com.mybuz.sla.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class SlaTrackingDTO {
    private String id;
    private String entityId;
    private String entityType;
    private String slaDefinitionId;
    private LocalDateTime firstResponseDeadline;
    private LocalDateTime firstResponseActual;
    private String firstResponseStatus;
    private Integer firstResponseBreachMinutes;
    private LocalDateTime resolutionDeadline;
    private LocalDateTime resolutionActual;
    private String resolutionStatus;
    private Integer resolutionBreachMinutes;
    private Integer currentEscalationLevel;
    private LocalDateTime lastEscalationTime;
    private Boolean isBreached;
    private LocalDateTime breachTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getEntityId() {
        return entityId;
    }
    
    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }
    
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public String getSlaDefinitionId() {
        return slaDefinitionId;
    }
    
    public void setSlaDefinitionId(String slaDefinitionId) {
        this.slaDefinitionId = slaDefinitionId;
    }
    
    public LocalDateTime getFirstResponseDeadline() {
        return firstResponseDeadline;
    }
    
    public void setFirstResponseDeadline(LocalDateTime firstResponseDeadline) {
        this.firstResponseDeadline = firstResponseDeadline;
    }
    
    public LocalDateTime getFirstResponseActual() {
        return firstResponseActual;
    }
    
    public void setFirstResponseActual(LocalDateTime firstResponseActual) {
        this.firstResponseActual = firstResponseActual;
    }
    
    public String getFirstResponseStatus() {
        return firstResponseStatus;
    }
    
    public void setFirstResponseStatus(String firstResponseStatus) {
        this.firstResponseStatus = firstResponseStatus;
    }
    
    public Integer getFirstResponseBreachMinutes() {
        return firstResponseBreachMinutes;
    }
    
    public void setFirstResponseBreachMinutes(Integer firstResponseBreachMinutes) {
        this.firstResponseBreachMinutes = firstResponseBreachMinutes;
    }
    
    public LocalDateTime getResolutionDeadline() {
        return resolutionDeadline;
    }
    
    public void setResolutionDeadline(LocalDateTime resolutionDeadline) {
        this.resolutionDeadline = resolutionDeadline;
    }
    
    public LocalDateTime getResolutionActual() {
        return resolutionActual;
    }
    
    public void setResolutionActual(LocalDateTime resolutionActual) {
        this.resolutionActual = resolutionActual;
    }
    
    public String getResolutionStatus() {
        return resolutionStatus;
    }
    
    public void setResolutionStatus(String resolutionStatus) {
        this.resolutionStatus = resolutionStatus;
    }
    
    public Integer getResolutionBreachMinutes() {
        return resolutionBreachMinutes;
    }
    
    public void setResolutionBreachMinutes(Integer resolutionBreachMinutes) {
        this.resolutionBreachMinutes = resolutionBreachMinutes;
    }
    
    public Integer getCurrentEscalationLevel() {
        return currentEscalationLevel;
    }
    
    public void setCurrentEscalationLevel(Integer currentEscalationLevel) {
        this.currentEscalationLevel = currentEscalationLevel;
    }
    
    public LocalDateTime getLastEscalationTime() {
        return lastEscalationTime;
    }
    
    public void setLastEscalationTime(LocalDateTime lastEscalationTime) {
        this.lastEscalationTime = lastEscalationTime;
    }
    
    public Boolean getIsBreached() {
        return isBreached;
    }
    
    public void setIsBreached(Boolean isBreached) {
        this.isBreached = isBreached;
    }
    
    public LocalDateTime getBreachTime() {
        return breachTime;
    }
    
    public void setBreachTime(LocalDateTime breachTime) {
        this.breachTime = breachTime;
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

