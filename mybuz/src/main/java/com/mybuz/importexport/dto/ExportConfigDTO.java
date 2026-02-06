package com.mybuz.importexport.dto;

import java.util.List;

public class ExportConfigDTO {
    private String entityType;
    private String fileType; // CSV, XLSX, PDF
    private List<String> fieldNames; // Fields to export
    private String filterCriteria; // JSON filter criteria
    private boolean includeHeaders = true;
    private String dateFormat = "yyyy-MM-dd";
    private String numberFormat;
    private boolean includeCustomFields = false;
    private String templateId; // PDF template ID if applicable
    
    // Getters and Setters
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public String getFileType() {
        return fileType;
    }
    
    public void setFileType(String fileType) {
        this.fileType = fileType;
    }
    
    public List<String> getFieldNames() {
        return fieldNames;
    }
    
    public void setFieldNames(List<String> fieldNames) {
        this.fieldNames = fieldNames;
    }
    
    public String getFilterCriteria() {
        return filterCriteria;
    }
    
    public void setFilterCriteria(String filterCriteria) {
        this.filterCriteria = filterCriteria;
    }
    
    public boolean isIncludeHeaders() {
        return includeHeaders;
    }
    
    public void setIncludeHeaders(boolean includeHeaders) {
        this.includeHeaders = includeHeaders;
    }
    
    public String getDateFormat() {
        return dateFormat;
    }
    
    public void setDateFormat(String dateFormat) {
        this.dateFormat = dateFormat;
    }
    
    public String getNumberFormat() {
        return numberFormat;
    }
    
    public void setNumberFormat(String numberFormat) {
        this.numberFormat = numberFormat;
    }
    
    public boolean isIncludeCustomFields() {
        return includeCustomFields;
    }
    
    public void setIncludeCustomFields(boolean includeCustomFields) {
        this.includeCustomFields = includeCustomFields;
    }
    
    public String getTemplateId() {
        return templateId;
    }
    
    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }
}

