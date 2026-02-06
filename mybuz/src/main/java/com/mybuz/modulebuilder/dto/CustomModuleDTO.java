package com.mybuz.modulebuilder.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class CustomModuleDTO {
    private UUID id;
    
    @NotBlank
    private String moduleName;
    
    @NotBlank
    private String displayName;
    
    private String description;
    private String tableName;
    private Boolean isActive;
    private String icon;
    private String menuLabel;
    private Integer menuOrder;
    private Boolean hasActivities;
    private Boolean hasNotes;
    private Boolean hasAttachments;
    private Boolean hasAudit;
    private Object moduleConfig;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Transient fields
    private List<CustomFieldDTO> fields;
    private Long recordCount;
    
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
    
    public Object getModuleConfig() {
        return moduleConfig;
    }
    
    public void setModuleConfig(Object moduleConfig) {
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
    
    public List<CustomFieldDTO> getFields() {
        return fields;
    }
    
    public void setFields(List<CustomFieldDTO> fields) {
        this.fields = fields;
    }
    
    public Long getRecordCount() {
        return recordCount;
    }
    
    public void setRecordCount(Long recordCount) {
        this.recordCount = recordCount;
    }
}

