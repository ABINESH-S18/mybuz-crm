package com.mybuz.bulk.dto;

import java.util.List;
import java.util.Map;

public class BulkOperationPreviewDTO {
    private Integer totalRecords;
    private List<Map<String, Object>> sampleRecords;
    private Map<String, Object> previewChanges;
    private List<String> warnings;
    
    // Getters and Setters
    public Integer getTotalRecords() {
        return totalRecords;
    }
    
    public void setTotalRecords(Integer totalRecords) {
        this.totalRecords = totalRecords;
    }
    
    public List<Map<String, Object>> getSampleRecords() {
        return sampleRecords;
    }
    
    public void setSampleRecords(List<Map<String, Object>> sampleRecords) {
        this.sampleRecords = sampleRecords;
    }
    
    public Map<String, Object> getPreviewChanges() {
        return previewChanges;
    }
    
    public void setPreviewChanges(Map<String, Object> previewChanges) {
        this.previewChanges = previewChanges;
    }
    
    public List<String> getWarnings() {
        return warnings;
    }
    
    public void setWarnings(List<String> warnings) {
        this.warnings = warnings;
    }
}

