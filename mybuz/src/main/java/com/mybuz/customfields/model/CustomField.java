package com.mybuz.customfields.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "custom_fields", indexes = {
    @Index(name = "idx_custom_fields_entity_type", columnList = "entity_type"),
    @Index(name = "idx_custom_fields_active", columnList = "is_active")
})
public class CustomField {
    
    public enum FieldType {
        TEXT,
        TEXTAREA,
        NUMBER,
        DECIMAL,
        DATE,
        DATETIME,
        BOOLEAN,
        DROPDOWN,
        MULTISELECT,
        URL,
        EMAIL,
        PHONE,
        CURRENCY,
        PERCENT,
        FILE,
        IMAGE
    }
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Column(name = "field_name", nullable = false, length = 255)
    private String fieldName;
    
    @NotBlank
    @Column(name = "field_label", nullable = false, length = 255)
    private String fieldLabel;
    
    @NotBlank
    @Column(name = "entity_type", nullable = false, length = 100)
    private String entityType; // Account, Contact, Lead, Opportunity, etc.
    
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "field_type", nullable = false, length = 50)
    private FieldType fieldType;
    
    @Column(name = "field_help_text", length = 500)
    private String fieldHelpText;
    
    @Column(name = "is_required", nullable = false)
    private Boolean isRequired = false;
    
    @Column(name = "is_unique", nullable = false)
    private Boolean isUnique = false;
    
    @Column(name = "default_value", columnDefinition = "TEXT")
    private String defaultValue;
    
    @Column(name = "validation_rule", columnDefinition = "TEXT")
    private String validationRule; // JSON for validation rules
    
    @Column(name = "options", columnDefinition = "TEXT")
    private String options; // JSON array for dropdown/multiselect options
    
    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "is_searchable", nullable = false)
    private Boolean isSearchable = true;
    
    @Column(name = "is_auditable", nullable = false)
    private Boolean isAuditable = true;
    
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
    
    public FieldType getFieldType() {
        return fieldType;
    }
    
    public void setFieldType(FieldType fieldType) {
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

