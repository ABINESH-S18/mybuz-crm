package com.mybuz.customfields.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class CustomFieldValueDTO {
    private UUID id;
    private UUID customFieldId;
    private String customFieldName;
    private String customFieldLabel;
    private String entityType;
    private UUID entityId;
    private Object value; // Generic value
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public UUID getCustomFieldId() {
        return customFieldId;
    }
    
    public void setCustomFieldId(UUID customFieldId) {
        this.customFieldId = customFieldId;
    }
    
    public String getCustomFieldName() {
        return customFieldName;
    }
    
    public void setCustomFieldName(String customFieldName) {
        this.customFieldName = customFieldName;
    }
    
    public String getCustomFieldLabel() {
        return customFieldLabel;
    }
    
    public void setCustomFieldLabel(String customFieldLabel) {
        this.customFieldLabel = customFieldLabel;
    }
    
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public UUID getEntityId() {
        return entityId;
    }
    
    public void setEntityId(UUID entityId) {
        this.entityId = entityId;
    }
    
    public Object getValue() {
        return value;
    }
    
    public void setValue(Object value) {
        this.value = value;
    }
}

