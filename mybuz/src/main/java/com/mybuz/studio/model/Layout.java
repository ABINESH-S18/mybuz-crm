package com.mybuz.studio.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "layouts", indexes = {
    @Index(name = "idx_layouts_entity", columnList = "entity_type"),
    @Index(name = "idx_layouts_user", columnList = "user_id"),
    @Index(name = "idx_layouts_view", columnList = "view_type")
})
public class Layout {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Column(name = "entity_type", nullable = false, length = 100)
    private String entityType; // e.g., "Account", "Contact", "CustomModule"
    
    @NotBlank
    @Column(name = "view_type", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private ViewType viewType;
    
    @Column(name = "user_id", length = 255)
    private String userId; // Null for global layouts
    
    @Column(name = "layout_name", length = 255)
    private String layoutName;
    
    @Column(name = "layout_config", columnDefinition = "TEXT", nullable = false)
    private String layoutConfig; // JSON for layout structure
    
    @Column(name = "is_default", nullable = false)
    private Boolean isDefault = false;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "created_by", nullable = false, length = 255)
    private String createdBy;
    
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
    
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public ViewType getViewType() {
        return viewType;
    }
    
    public void setViewType(ViewType viewType) {
        this.viewType = viewType;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getLayoutName() {
        return layoutName;
    }
    
    public void setLayoutName(String layoutName) {
        this.layoutName = layoutName;
    }
    
    public String getLayoutConfig() {
        return layoutConfig;
    }
    
    public void setLayoutConfig(String layoutConfig) {
        this.layoutConfig = layoutConfig;
    }
    
    public Boolean getIsDefault() {
        return isDefault;
    }
    
    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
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
    
    public enum ViewType {
        LIST_VIEW, DETAIL_VIEW, EDIT_VIEW, QUICK_CREATE, SEARCH_VIEW
    }
}

