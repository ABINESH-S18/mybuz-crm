package com.mybuz.modulebuilder.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "custom_modules", indexes = {
    @Index(name = "idx_custom_modules_name", columnList = "module_name", unique = true),
    @Index(name = "idx_custom_modules_active", columnList = "is_active")
})
public class CustomModule {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Column(name = "module_name", unique = true, nullable = false, length = 100)
    private String moduleName; // e.g., "custom_product"
    
    @NotBlank
    @Column(name = "display_name", nullable = false, length = 255)
    private String displayName; // e.g., "Custom Product"
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "table_name", nullable = false, length = 100)
    private String tableName; // Generated table name
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = false; // Must be activated after creation
    
    @Column(name = "icon", length = 100)
    private String icon; // Icon class or URL
    
    @Column(name = "menu_label", length = 255)
    private String menuLabel;
    
    @Column(name = "menu_order")
    private Integer menuOrder = 0;
    
    @Column(name = "has_activities", nullable = false)
    private Boolean hasActivities = true;
    
    @Column(name = "has_notes", nullable = false)
    private Boolean hasNotes = true;
    
    @Column(name = "has_attachments", nullable = false)
    private Boolean hasAttachments = true;
    
    @Column(name = "has_audit", nullable = false)
    private Boolean hasAudit = true;
    
    @Column(name = "module_config", columnDefinition = "TEXT")
    private String moduleConfig; // JSON for additional configuration
    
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
        if (tableName == null || tableName.isEmpty()) {
            tableName = generateTableName(moduleName);
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    private String generateTableName(String moduleName) {
        return "custom_" + moduleName.toLowerCase().replaceAll("[^a-z0-9]", "_");
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getModuleName() {
        return moduleName;
    }
    
    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getTableName() {
        return tableName;
    }
    
    public void setTableName(String tableName) {
        this.tableName = tableName;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public String getIcon() {
        return icon;
    }
    
    public void setIcon(String icon) {
        this.icon = icon;
    }
    
    public String getMenuLabel() {
        return menuLabel;
    }
    
    public void setMenuLabel(String menuLabel) {
        this.menuLabel = menuLabel;
    }
    
    public Integer getMenuOrder() {
        return menuOrder;
    }
    
    public void setMenuOrder(Integer menuOrder) {
        this.menuOrder = menuOrder;
    }
    
    public Boolean getHasActivities() {
        return hasActivities;
    }
    
    public void setHasActivities(Boolean hasActivities) {
        this.hasActivities = hasActivities;
    }
    
    public Boolean getHasNotes() {
        return hasNotes;
    }
    
    public void setHasNotes(Boolean hasNotes) {
        this.hasNotes = hasNotes;
    }
    
    public Boolean getHasAttachments() {
        return hasAttachments;
    }
    
    public void setHasAttachments(Boolean hasAttachments) {
        this.hasAttachments = hasAttachments;
    }
    
    public Boolean getHasAudit() {
        return hasAudit;
    }
    
    public void setHasAudit(Boolean hasAudit) {
        this.hasAudit = hasAudit;
    }
    
    public String getModuleConfig() {
        return moduleConfig;
    }
    
    public void setModuleConfig(String moduleConfig) {
        this.moduleConfig = moduleConfig;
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
}

