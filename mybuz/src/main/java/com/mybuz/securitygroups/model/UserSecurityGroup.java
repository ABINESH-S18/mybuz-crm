package com.mybuz.securitygroups.model;

import jakarta.persistence.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "user_security_groups", indexes = {
    @Index(name = "idx_user_groups_user", columnList = "user_id"),
    @Index(name = "idx_user_groups_group", columnList = "security_group_id"),
    @Index(name = "idx_user_groups_unique", columnList = "user_id, security_group_id", unique = true)
})
public class UserSecurityGroup {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @Column(name = "user_id", nullable = false, length = 255)
    private String userId;
    
    @Column(name = "security_group_id", nullable = false)
    private UUID securityGroupId;
    
    @Column(name = "is_primary", nullable = false)
    private Boolean isPrimary = false; // Primary group for user
    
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
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public UUID getSecurityGroupId() {
        return securityGroupId;
    }
    
    public void setSecurityGroupId(UUID securityGroupId) {
        this.securityGroupId = securityGroupId;
    }
    
    public Boolean getIsPrimary() {
        return isPrimary;
    }
    
    public void setIsPrimary(Boolean isPrimary) {
        this.isPrimary = isPrimary;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

