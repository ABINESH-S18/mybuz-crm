package com.mybuz.sla.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "sla_tracking")
public class SlaTracking {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotNull
    @Column(name = "entity_id", nullable = false)
    private UUID entityId; // Case ID
    
    @Column(name = "entity_type", length = 50, nullable = false)
    private String entityType; // Case
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sla_definition_id")
    private SlaDefinition slaDefinition;
    
    @Column(name = "first_response_deadline")
    private LocalDateTime firstResponseDeadline;
    
    @Column(name = "first_response_actual")
    private LocalDateTime firstResponseActual;
    
    @Column(name = "first_response_status", length = 50)
    private String firstResponseStatus; // OnTime, Overdue, Pending
    
    @Column(name = "first_response_breach_minutes")
    private Integer firstResponseBreachMinutes;
    
    @Column(name = "resolution_deadline")
    private LocalDateTime resolutionDeadline;
    
    @Column(name = "resolution_actual")
    private LocalDateTime resolutionActual;
    
    @Column(name = "resolution_status", length = 50)
    private String resolutionStatus; // OnTime, Overdue, Pending
    
    @Column(name = "resolution_breach_minutes")
    private Integer resolutionBreachMinutes;
    
    @Column(name = "current_escalation_level")
    private Integer currentEscalationLevel = 0;
    
    @Column(name = "last_escalation_time")
    private LocalDateTime lastEscalationTime;
    
    @Column(name = "is_breached")
    private Boolean isBreached = false;
    
    @Column(name = "breach_time")
    private LocalDateTime breachTime;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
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
    
    public UUID getEntityId() {
        return entityId;
    }
    
    public void setEntityId(UUID entityId) {
        this.entityId = entityId;
    }
    
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public SlaDefinition getSlaDefinition() {
        return slaDefinition;
    }
    
    public void setSlaDefinition(SlaDefinition slaDefinition) {
        this.slaDefinition = slaDefinition;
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

