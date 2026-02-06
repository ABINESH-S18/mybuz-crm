package com.mybuz.dynamicfields.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "dynamic_fields", indexes = {
    @Index(name = "idx_dynamic_fields_entity", columnList = "entity_type"),
    @Index(name = "idx_dynamic_fields_name", columnList = "entity_type, field_name", unique = true)
})
public class DynamicField {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Column(name = "entity_type", nullable = false, length = 100)
    private String entityType; // e.g., "Account", "Contact", "Lead"
    
    @NotBlank
    @Column(name = "field_name", nullable = false, length = 100)
    private String fieldName; // Database column name
    
    @NotBlank
    @Column(name = "field_label", nullable = false, length = 255)
    private String fieldLabel; // Display label
    
    @NotNull
    @Column(name = "field_type", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private FieldType fieldType;
    
    @Column(name = "is_required", nullable = false)
    private Boolean isRequired = false;
    
    @Column(name = "is_unique", nullable = false)
    private Boolean isUnique = false;
    
    @Column(name = "default_value", length = 500)
    private String defaultValue;
    
    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;
    
    @Column(name = "help_text", length = 500)
    private String helpText;
    
    @Column(name = "validation_rules", columnDefinition = "TEXT")
    private String validationRules; // JSON for validation rules
    
    @Column(name = "options", columnDefinition = "TEXT")
    private String options; // JSON array for select/picklist options
    
    @Column(name = "is_searchable", nullable = false)
    private Boolean isSearchable = true;
    
    @Column(name = "is_list_view", nullable = false)
    private Boolean isListView = true;
    
    @Column(name = "is_detail_view", nullable = false)
    private Boolean isDetailView = true;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "column_added", nullable = false)
    private Boolean columnAdded = false; // Whether column has been added to table
    
    @Column(name = "created_by", nullable = false, length = 255)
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
    
    public FieldType getFieldType() {
        return fieldType;
    }
    
    public void setFieldType(FieldType fieldType) {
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
    
    public String getValidationRules() {
        return validationRules;
    }
    
    public void setValidationRules(String validationRules) {
        this.validationRules = validationRules;
    }
    
    public String getOptions() {
        return options;
    }
    
    public void setOptions(String options) {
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
    
    public enum FieldType {
        TEXT, TEXTAREA, NUMBER, DECIMAL, DATE, DATETIME, BOOLEAN, 
        PICKLIST, MULTISELECT, URL, EMAIL, PHONE, CURRENCY, PERCENT
    }
}

