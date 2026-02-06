package com.mybuz.audit.model;

import jakarta.persistence.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "audit_logs", indexes = {
    @Index(name = "idx_audit_logs_entity_type", columnList = "entity_type"),
    @Index(name = "idx_audit_logs_entity_id", columnList = "entity_id"),
    @Index(name = "idx_audit_logs_user_id", columnList = "user_id"),
    @Index(name = "idx_audit_logs_action", columnList = "action"),
    @Index(name = "idx_audit_logs_created_at", columnList = "created_at")
})
public class AuditLog {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @Column(name = "entity_type", length = 100, nullable = false)
    private String entityType; // Account, Contact, Lead, etc.
    
    @Column(name = "entity_id", length = 255, nullable = false)
    private String entityId; // UUID of the entity
    
    @Column(name = "action", length = 50, nullable = false)
    private String action; // CREATE, UPDATE, DELETE, VIEW, EXPORT, etc.
    
    @Column(name = "user_id")
    private UUID userId; // User who performed the action
    
    @Column(name = "username", length = 255)
    private String username; // Username for quick reference
    
    @Column(name = "ip_address", length = 50)
    private String ipAddress; // IP address of the user
    
    @Column(name = "user_agent", length = 500)
    private String userAgent; // User agent string
    
    @Column(name = "old_values", columnDefinition = "TEXT")
    private String oldValues; // JSON of old values (for UPDATE)
    
    @Column(name = "new_values", columnDefinition = "TEXT")
    private String newValues; // JSON of new values (for CREATE/UPDATE)
    
    @Column(name = "changed_fields", columnDefinition = "TEXT")
    private String changedFields; // JSON array of changed field names
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description; // Human-readable description
    
    @Column(name = "service_name", length = 100)
    private String serviceName; // Service that created the log
    
    @Column(name = "request_id", length = 255)
    private String requestId; // Request ID for tracing
    
    @Column(name = "status", length = 50)
    private String status; // SUCCESS, FAILURE, ERROR
    
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage; // Error message if status is ERROR
    
    @Column(name = "duration_ms")
    private Long durationMs; // Duration in milliseconds
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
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
    
    public String getAction() {
        return action;
    }
    
    public void setAction(String action) {
        this.action = action;
    }
    
    public UUID getUserId() {
        return userId;
    }
    
    public void setUserId(UUID userId) {
        this.userId = userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
    
    public String getUserAgent() {
        return userAgent;
    }
    
    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }
    
    public String getOldValues() {
        return oldValues;
    }
    
    public void setOldValues(String oldValues) {
        this.oldValues = oldValues;
    }
    
    public String getNewValues() {
        return newValues;
    }
    
    public void setNewValues(String newValues) {
        this.newValues = newValues;
    }
    
    public String getChangedFields() {
        return changedFields;
    }
    
    public void setChangedFields(String changedFields) {
        this.changedFields = changedFields;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getServiceName() {
        return serviceName;
    }
    
    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }
    
    public String getRequestId() {
        return requestId;
    }
    
    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public Long getDurationMs() {
        return durationMs;
    }
    
    public void setDurationMs(Long durationMs) {
        this.durationMs = durationMs;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

