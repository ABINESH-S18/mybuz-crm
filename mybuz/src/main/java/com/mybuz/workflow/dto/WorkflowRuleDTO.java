package com.mybuz.workflow.dto;

public class WorkflowRuleDTO {
    private String id;
    private String actionType;
    private String actionConfig;
    private String conditionField;
    private String conditionOperator;
    private String conditionValue;
    private Integer sortOrder;
    private Boolean isActive;
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getActionType() {
        return actionType;
    }
    
    public void setActionType(String actionType) {
        this.actionType = actionType;
    }
    
    public String getActionConfig() {
        return actionConfig;
    }
    
    public void setActionConfig(String actionConfig) {
        this.actionConfig = actionConfig;
    }
    
    public String getConditionField() {
        return conditionField;
    }
    
    public void setConditionField(String conditionField) {
        this.conditionField = conditionField;
    }
    
    public String getConditionOperator() {
        return conditionOperator;
    }
    
    public void setConditionOperator(String conditionOperator) {
        this.conditionOperator = conditionOperator;
    }
    
    public String getConditionValue() {
        return conditionValue;
    }
    
    public void setConditionValue(String conditionValue) {
        this.conditionValue = conditionValue;
    }
    
    public Integer getSortOrder() {
        return sortOrder;
    }
    
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}

