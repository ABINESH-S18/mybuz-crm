package com.mybuz.sla.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "sla_escalation_history")
public class SlaEscalationHistory {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotNull
    @Column(name = "entity_id", nullable = false)
    private UUID entityId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "escalation_rule_id")
    private SlaEscalationRule escalationRule;
    
    @Column(name = "escalation_level", nullable = false)
    private Integer escalationLevel;
    
    @Column(name = "escalation_type", length = 50)
    private String escalationType;
    
    @Column(name = "escalated_to_user_id")
    private UUID escalatedToUserId;
    
    @Column(name = "escalated_to_role", length = 100)
    private String escalatedToRole;
    
    @Column(name = "escalation_reason", columnDefinition = "TEXT")
    private String escalationReason;
    
    @Column(name = "escalation_time", nullable = false)
    private LocalDateTime escalationTime;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (escalationTime == null) {
            escalationTime = LocalDateTime.now();
        }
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
    
    public SlaEscalationRule getEscalationRule() {
        return escalationRule;
    }
    
    public void setEscalationRule(SlaEscalationRule escalationRule) {
        this.escalationRule = escalationRule;
    }
    
    public Integer getEscalationLevel() {
        return escalationLevel;
    }
    
    public void setEscalationLevel(Integer escalationLevel) {
        this.escalationLevel = escalationLevel;
    }
    
    public String getEscalationType() {
        return escalationType;
    }
    
    public void setEscalationType(String escalationType) {
        this.escalationType = escalationType;
    }
    
    public UUID getEscalatedToUserId() {
        return escalatedToUserId;
    }
    
    public void setEscalatedToUserId(UUID escalatedToUserId) {
        this.escalatedToUserId = escalatedToUserId;
    }
    
    public String getEscalatedToRole() {
        return escalatedToRole;
    }
    
    public void setEscalatedToRole(String escalatedToRole) {
        this.escalatedToRole = escalatedToRole;
    }
    
    public String getEscalationReason() {
        return escalationReason;
    }
    
    public void setEscalationReason(String escalationReason) {
        this.escalationReason = escalationReason;
    }
    
    public LocalDateTime getEscalationTime() {
        return escalationTime;
    }
    
    public void setEscalationTime(LocalDateTime escalationTime) {
        this.escalationTime = escalationTime;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

