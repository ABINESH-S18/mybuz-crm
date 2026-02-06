package com.mybuz.securitygroups.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "acl_rules", indexes = {
    @Index(name = "idx_acl_rules_group", columnList = "security_group_id"),
    @Index(name = "idx_acl_rules_entity", columnList = "entity_type, entity_id"),
    @Index(name = "idx_acl_rules_resource", columnList = "resource_type, resource_id")
})
public class ACLRule {
    
    public enum AccessLevel {
        NONE,
        READ,
        WRITE,
        DELETE,
        ALL
    }
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @Column(name = "security_group_id", nullable = false)
    private UUID securityGroupId;
    
    @NotBlank
    @Column(name = "entity_type", nullable = false, length = 100)
    private String entityType; // Account, Contact, Lead, etc.
    
    @Column(name = "entity_id", length = 255)
    private String entityId; // Specific entity ID, null = all entities of this type
    
    @NotBlank
    @Column(name = "resource_type", nullable = false, length = 100)
    private String resourceType; // record, field, action, etc.
    
    @Column(name = "resource_id", length = 255)
    private String resourceId; // Specific resource ID, null = all resources of this type
    
    @Enumerated(EnumType.STRING)
    @Column(name = "access_level", nullable = false, length = 50)
    private AccessLevel accessLevel;
    
    @Column(name = "field_access", columnDefinition = "TEXT")
    private String fieldAccess; // JSON: field-level permissions
    
    @Column(name = "conditions", columnDefinition = "TEXT")
    private String conditions; // JSON: conditions for access (e.g., owner, team, etc.)
    
    @Column(name = "priority", nullable = false)
    private Integer priority = 0; // Higher priority rules evaluated first
    
    @Column(name = "is_active", nullable = false)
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
    
    public UUID getSecurityGroupId() {
        return securityGroupId;
    }
    
    public void setSecurityGroupId(UUID securityGroupId) {
        this.securityGroupId = securityGroupId;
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
    
    public AccessLevel getAccessLevel() {
        return accessLevel;
    }
    
    public void setAccessLevel(AccessLevel accessLevel) {
        this.accessLevel = accessLevel;
    }
    
    public String getFieldAccess() {
        return fieldAccess;
    }
    
    public void setFieldAccess(String fieldAccess) {
        this.fieldAccess = fieldAccess;
    }
    
    public String getConditions() {
        return conditions;
    }
    
    public void setConditions(String conditions) {
        this.conditions = conditions;
    }
    
    public Integer getPriority() {
        return priority;
    }
    
    public void setPriority(Integer priority) {
        this.priority = priority;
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

