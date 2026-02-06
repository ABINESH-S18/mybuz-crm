package com.mybuz.dynamicfields.dto;

import com.mybuz.dynamicfields.model.DynamicField;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public class DynamicFieldDTO {
    private UUID id;
    
    @NotBlank
    private String entityType;
    
    @NotBlank
    private String fieldName;
    
    @NotBlank
    private String fieldLabel;
    
    @NotNull
    private DynamicField.FieldType fieldType;
    
    private Boolean isRequired = false;
    private Boolean isUnique = false;
    private String defaultValue;
    private Integer displayOrder = 0;
    private String helpText;
    private Object validationRules;
    private List<String> options;
    private Boolean isSearchable = true;
    private Boolean isListView = true;
    private Boolean isDetailView = true;
    private Boolean isActive = true;
    private Boolean columnAdded = false;
    private String createdBy;
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public String getFieldName() {
        return fieldName;
    }
    
    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }
    
    public String getFieldLabel() {
        return fieldLabel;
    }
    
    public void setFieldLabel(String fieldLabel) {
        this.fieldLabel = fieldLabel;
    }
    
    public DynamicField.FieldType getFieldType() {
        return fieldType;
    }
    
    public void setFieldType(DynamicField.FieldType fieldType) {
        this.fieldType = fieldType;
    }
    
    public Boolean getIsRequired() {
        return isRequired;
    }
    
    public void setIsRequired(Boolean isRequired) {
        this.isRequired = isRequired;
    }
    
    public Boolean getIsUnique() {
        return isUnique;
    }
    
    public void setIsUnique(Boolean isUnique) {
        this.isUnique = isUnique;
    }
    
    public String getDefaultValue() {
        return defaultValue;
    }
    
    public void setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
    }
    
    public Integer getDisplayOrder() {
        return displayOrder;
    }
    
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
    
    public String getHelpText() {
        return helpText;
    }
    
    public void setHelpText(String helpText) {
        this.helpText = helpText;
    }
    
    public Object getValidationRules() {
        return validationRules;
    }
    
    public void setValidationRules(Object validationRules) {
        this.validationRules = validationRules;
    }
    
    public List<String> getOptions() {
        return options;
    }
    
    public void setOptions(List<String> options) {
        this.options = options;
    }
    
    public Boolean getIsSearchable() {
        return isSearchable;
    }
    
    public void setIsSearchable(Boolean isSearchable) {
        this.isSearchable = isSearchable;
    }
    
    public Boolean getIsListView() {
        return isListView;
    }
    
    public void setIsListView(Boolean isListView) {
        this.isListView = isListView;
    }
    
    public Boolean getIsDetailView() {
        return isDetailView;
    }
    
    public void setIsDetailView(Boolean isDetailView) {
        this.isDetailView = isDetailView;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public Boolean getColumnAdded() {
        return columnAdded;
    }
    
    public void setColumnAdded(Boolean columnAdded) {
        this.columnAdded = columnAdded;
    }
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
}

