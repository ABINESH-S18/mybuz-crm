package com.mybuz.duplicate.dto;

import java.util.Map;

public class DuplicateCheckRequest {
    private String moduleName;
    private String recordId; // Optional, for checking existing record
    private Map<String, Object> recordData;
    
    // Getters and Setters
    public String getModuleName() {
        return moduleName;
    }
    
    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }
    
    public String getRecordId() {
        return recordId;
    }
    
    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }
    
    public Map<String, Object> getRecordData() {
        return recordData;
    }
    
    public void setRecordData(Map<String, Object> recordData) {
        this.recordData = recordData;
    }
}

