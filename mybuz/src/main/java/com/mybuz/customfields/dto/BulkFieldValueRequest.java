package com.mybuz.customfields.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import java.util.UUID;

public class BulkFieldValueRequest {
    
    @NotBlank
    private String entityType;
    
    @NotNull
    private UUID entityId;
    
    @NotNull
    private Map<UUID, Object> fieldValues; // Map of customFieldId -> value
    
    // Getters and Setters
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
    
    public Map<UUID, Object> getFieldValues() {
        return fieldValues;
    }
    
    public void setFieldValues(Map<UUID, Object> fieldValues) {
        this.fieldValues = fieldValues;
    }
}

