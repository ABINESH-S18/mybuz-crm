package com.mybuz.customfields.dto;

import com.mybuz.customfields.model.CustomField;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public class CustomFieldDTO {
    private UUID id;
    
    @NotBlank
    private String fieldName;
    
    @NotBlank
    private String fieldLabel;
    
    @NotBlank
    private String entityType;
    
    @NotNull
    private CustomField.FieldType fieldType;
    
    private String fieldHelpText;
    private Boolean isRequired = false;
    private Boolean isUnique = false;
    private String defaultValue;
    private String validationRule;
    private String options; // JSON array for dropdown/multiselect
    private Integer displayOrder = 0;
    private Boolean isActive = true;
    private Boolean isSearchable = true;
    private Boolean isAuditable = true;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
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
    
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public CustomField.FieldType getFieldType() {
        return fieldType;
    }
    
    public void setFieldType(CustomField.FieldType fieldType) {
        this.fieldType = fieldType;
    }
    
    public String getFieldHelpText() {
        return fieldHelpText;
    }
    
    public void setFieldHelpText(String fieldHelpText) {
        this.fieldHelpText = fieldHelpText;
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
    
    public String getValidationRule() {
        return validationRule;
    }
    
    public void setValidationRule(String validationRule) {
        this.validationRule = validationRule;
    }
    
    public String getOptions() {
        return options;
    }
    
    public void setOptions(String options) {
        this.options = options;
    }
    
    public Integer getDisplayOrder() {
        return displayOrder;
    }
    
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public Boolean getIsSearchable() {
        return isSearchable;
    }
    
    public void setIsSearchable(Boolean isSearchable) {
        this.isSearchable = isSearchable;
    }
    
    public Boolean getIsAuditable() {
        return isAuditable;
    }
    
    public void setIsAuditable(Boolean isAuditable) {
        this.isAuditable = isAuditable;
    }
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

