package com.mybuz.importexport.dto;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ImportPreviewDTO {
    private List<String> headers;
    private List<HashMap<String, String>> sampleRows; // First 10 rows
    private int totalRows;
    private Map<String, String> suggestedMappings; // Auto-detected field mappings
    private List<String> validationErrors;
    
    // Getters and Setters
    public List<String> getHeaders() {
        return headers;
    }
    
    public void setHeaders(List<String> headers) {
        this.headers = headers;
    }
    
    public List<HashMap<String, String>> getSampleRows() {
        return sampleRows;
    }
    
    public void setSampleRows(List<HashMap<String, String>> list) {
        this.sampleRows = list;
    }
    
    public int getTotalRows() {
        return totalRows;
    }
    
    public void setTotalRows(int totalRows) {
        this.totalRows = totalRows;
    }
    
    public Map<String, String> getSuggestedMappings() {
        return suggestedMappings;
    }
    
    public void setSuggestedMappings(Map<String, String> suggestedMappings) {
        this.suggestedMappings = suggestedMappings;
    }
    
    public List<String> getValidationErrors() {
        return validationErrors;
    }
    
    public void setValidationErrors(List<String> validationErrors) {
        this.validationErrors = validationErrors;
    }
}

