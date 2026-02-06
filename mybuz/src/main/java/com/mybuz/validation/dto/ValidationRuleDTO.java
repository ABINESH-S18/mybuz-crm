package com.mybuz.validation.dto;

import com.mybuz.validation.model.ValidationRule;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.UUID;

public class ValidationRuleDTO {
    private UUID id;
    
    @NotBlank
    private String ruleName;
    
    @NotBlank
    private String entityType;
    
    private String fieldName;
    
    @NotNull
    private ValidationRule.RuleType ruleType;
    
    @NotBlank
    private String ruleExpression;
    
    private String errorMessage;
    private ValidationRule.ValidationTrigger validationTrigger = ValidationRule.ValidationTrigger.ON_SAVE;
    private Integer priority = 0;
    private Boolean isActive = true;
    private Boolean isBlocking = true;
    private String description;
    private String relatedFields;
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
    
    public String getRuleName() {
        return ruleName;
    }
    
    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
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
    
    public ValidationRule.RuleType getRuleType() {
        return ruleType;
    }
    
    public void setRuleType(ValidationRule.RuleType ruleType) {
        this.ruleType = ruleType;
    }
    
    public String getRuleExpression() {
        return ruleExpression;
    }
    
    public void setRuleExpression(String ruleExpression) {
        this.ruleExpression = ruleExpression;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public ValidationRule.ValidationTrigger getValidationTrigger() {
        return validationTrigger;
    }
    
    public void setValidationTrigger(ValidationRule.ValidationTrigger validationTrigger) {
        this.validationTrigger = validationTrigger;
    }
    
    public Integer getPriority() {
        return priority;
    }
    
    public void setPriority(Integer priority) {
        this.priority = priority;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public Boolean getIsBlocking() {
        return isBlocking;
    }
    
    public void setIsBlocking(Boolean isBlocking) {
        this.isBlocking = isBlocking;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getRelatedFields() {
        return relatedFields;
    }
    
    public void setRelatedFields(String relatedFields) {
        this.relatedFields = relatedFields;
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

