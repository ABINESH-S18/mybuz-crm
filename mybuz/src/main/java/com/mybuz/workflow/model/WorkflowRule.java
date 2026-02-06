package com.mybuz.workflow.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.GenericGenerator;

import java.util.UUID;

@Entity
@Table(name = "workflow_rules")
public class WorkflowRule {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @Column(name = "workflow_id", nullable = false)
    private UUID workflowId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id", insertable = false, updatable = false)
    private Workflow workflow;
    
    @NotBlank
    @Column(name = "action_type", length = 50, nullable = false)
    private String actionType; // UpdateField, SendEmail, CreateTask, CreateNotification, AssignUser, ChangeStatus, etc.
    
    @Column(name = "action_config", columnDefinition = "TEXT")
    private String actionConfig; // JSON configuration for the action
    
    @Column(name = "condition_field", length = 100)
    private String conditionField; // Field to check in condition
    
    @Column(name = "condition_operator", length = 20)
    private String conditionOperator; // equals, notEquals, contains, greaterThan, lessThan, etc.
    
    @Column(name = "condition_value", length = 255)
    private String conditionValue; // Value to compare against
    
    @Column(name = "sort_order")
    private Integer sortOrder = 0;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public UUID getWorkflowId() {
        return workflowId;
    }
    
    public void setWorkflowId(UUID workflowId) {
        this.workflowId = workflowId;
    }
    
    public Workflow getWorkflow() {
        return workflow;
    }
    
    public void setWorkflow(Workflow workflow) {
        this.workflow = workflow;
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

