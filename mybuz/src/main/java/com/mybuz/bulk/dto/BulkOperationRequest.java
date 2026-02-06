package com.mybuz.bulk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Map;

public class BulkOperationRequest {
    
    @NotBlank
    private String moduleName;
    
    @NotBlank
    private String operationType; // Update, Delete, Assign, StatusChange, Tag
    
    private String operationName;
    
    private String description;
    
    private Map<String, Object> criteria; // Filter criteria
    
    @NotEmpty
    private List<String> selectedIds; // Selected record IDs
    
    private Map<String, Object> updateData; // Fields to update
    
    // Getters and Setters
    public String getModuleName() {
        return moduleName;
    }
    
    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }
    
    public String getOperationType() {
        return operationType;
    }
    
    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }
    
    public String getOperationName() {
        return operationName;
    }
    
    public void setOperationName(String operationName) {
        this.operationName = operationName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Map<String, Object> getCriteria() {
        return criteria;
    }
    
    public void setCriteria(Map<String, Object> criteria) {
        this.criteria = criteria;
    }
    
    public List<String> getSelectedIds() {
        return selectedIds;
    }
    
    public void setSelectedIds(List<String> selectedIds) {
        this.selectedIds = selectedIds;
    }
    
    public Map<String, Object> getUpdateData() {
        return updateData;
    }
    
    public void setUpdateData(Map<String, Object> updateData) {
        this.updateData = updateData;
    }
}

