package com.mybuz.sla.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "sla_escalation_rules")
public class SlaEscalationRule {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sla_definition_id", nullable = false)
    private SlaDefinition slaDefinition;
    
    @NotNull
    @Column(name = "escalation_level", nullable = false)
    private Integer escalationLevel; // 1, 2, 3, etc.
    
    @Column(name = "trigger_time_minutes", nullable = false)
    private Integer triggerTimeMinutes; // Minutes from case creation
    
    @Column(name = "escalation_type", length = 50)
    private String escalationType; // Email, Notification, Assign, Escalate
    
    @Column(name = "escalate_to_user_id")
    private UUID escalateToUserId;
    
    @Column(name = "escalate_to_role", length = 100)
    private String escalateToRole;
    
    @Column(name = "notification_template", length = 255)
    private String notificationTemplate;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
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
    
    public SlaDefinition getSlaDefinition() {
        return slaDefinition;
    }
    
    public void setSlaDefinition(SlaDefinition slaDefinition) {
        this.slaDefinition = slaDefinition;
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
    
    public UUID getEscalateToUserId() {
        return escalateToUserId;
    }
    
    public void setEscalateToUserId(UUID escalateToUserId) {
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

