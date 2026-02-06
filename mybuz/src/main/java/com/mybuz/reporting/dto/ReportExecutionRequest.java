package com.mybuz.reporting.dto;

import java.util.Map;

public class ReportExecutionRequest {
    private Map<String, Object> parameters; // Report parameters
    private String outputFormat = "JSON"; // JSON, CSV, PDF, XLSX
    private String filterCriteria; // Additional filter criteria
    
    // Getters and Setters
    public Map<String, Object> getParameters() {
        return parameters;
    }
    
    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters;
    }
    
    public String getOutputFormat() {
        return outputFormat;
    }
    
    public void setOutputFormat(String outputFormat) {
        this.outputFormat = outputFormat;
    }
    
    public String getFilterCriteria() {
        return filterCriteria;
    }
    
    public void setFilterCriteria(String filterCriteria) {
        this.filterCriteria = filterCriteria;
    }
}

