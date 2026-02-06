package com.mybuz.importexport.dto;

import java.util.Map;

public class FieldMappingDTO {
    private String entityType;
    private Map<String, String> mappings; // CSV column -> Entity field
    private Map<String, String> defaultValues; // Entity field -> Default value
    private boolean skipHeaderRow = true;
    private boolean updateExisting = false; // Update existing records vs create new
    private String matchField; // Field to use for matching existing records
    
    // Getters and Setters
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public Map<String, String> getMappings() {
        return mappings;
    }
    
    public void setMappings(Map<String, String> mappings) {
        this.mappings = mappings;
    }
    
    public Map<String, String> getDefaultValues() {
        return defaultValues;
    }
    
    public void setDefaultValues(Map<String, String> defaultValues) {
        this.defaultValues = defaultValues;
    }
    
    public boolean isSkipHeaderRow() {
        return skipHeaderRow;
    }
    
    public void setSkipHeaderRow(boolean skipHeaderRow) {
        this.skipHeaderRow = skipHeaderRow;
    }
    
    public boolean isUpdateExisting() {
        return updateExisting;
    }
    
    public void setUpdateExisting(boolean updateExisting) {
        this.updateExisting = updateExisting;
    }
    
    public String getMatchField() {
        return matchField;
    }
    
    public void setMatchField(String matchField) {
        this.matchField = matchField;
    }
}

