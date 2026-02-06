package com.mybuz.validation.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "validation_rules", indexes = {
        @Index(name = "idx_validation_rules_entity", columnList = "entity_type"),
        @Index(name = "idx_validation_rules_active", columnList = "is_active"),
        @Index(name = "idx_validation_rules_priority", columnList = "priority")
})
public class ValidationRule {

    public enum RuleType {
        REQUIRED,
        UNIQUE,
        MIN_LENGTH,
        MAX_LENGTH,
        MIN_VALUE,
        MAX_VALUE,
        PATTERN,
        CUSTOM_EXPRESSION,
        CROSS_FIELD,
        DEPENDENCY
    }

    public enum ValidationTrigger {
        ON_CREATE,
        ON_UPDATE,
        ON_SAVE,
        ON_DELETE,
        ON_FIELD_CHANGE
    }

    @Id
    @GeneratedValue
    @org.hibernate.annotations.UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @NotBlank
    @Column(name = "rule_name", nullable = false, length = 255)
    private String ruleName;

    @NotBlank
    @Column(name = "entity_type", nullable = false, length = 100)
    private String entityType;

    @Column(name = "field_name", length = 255)
    private String fieldName; // null for cross-field rules

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "rule_type", nullable = false, length = 50)
    private RuleType ruleType;

    @NotBlank
    @Column(name = "rule_expression", columnDefinition = "TEXT", nullable = false)
    private String ruleExpression; // MVEL expression or pattern

    @Column(name = "error_message", length = 500)
    private String errorMessage;

    @Enumerated(EnumType.STRING)
    @Column(name = "validation_trigger", length = 50)
    private ValidationTrigger validationTrigger = ValidationTrigger.ON_SAVE;

    @Column(name = "priority", nullable = false)
    private Integer priority = 0; // Higher priority = evaluated first

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "is_blocking", nullable = false)
    private Boolean isBlocking = true; // If false, only warning

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "related_fields", columnDefinition = "TEXT")
    private String relatedFields; // JSON array for cross-field rules

    @Column(name = "created_by", length = 255)
    private String createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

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

    public RuleType getRuleType() {
        return ruleType;
    }

    public void setRuleType(RuleType ruleType) {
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

    public ValidationTrigger getValidationTrigger() {
        return validationTrigger;
    }

    public void setValidationTrigger(ValidationTrigger validationTrigger) {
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
