package com.mybuz.modulebuilder.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity(name = "ModuleBuilderCustomField")
@Table(name = "custom_module_fields", indexes = {
        @Index(name = "idx_fields_module", columnList = "module_id"),
        @Index(name = "idx_fields_order", columnList = "module_id, display_order")
})
public class CustomField {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @NotNull
    @Column(name = "module_id", nullable = false)
    private UUID moduleId;

    @NotBlank
    @Column(name = "field_name", nullable = false, length = 100)
    private String fieldName; // Database column name

    @NotBlank
    @Column(name = "field_label", nullable = false, length = 255)
    private String fieldLabel; // Display label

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

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (fieldName == null || fieldName.isEmpty()) {
            fieldName = generateFieldName(fieldLabel);
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    private String generateFieldName(String fieldLabel) {
        return fieldLabel.toLowerCase()
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_|_$", "");
    }

    // Getters and Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getModuleId() {
        return moduleId;
    }

    public void setModuleId(UUID moduleId) {
        this.moduleId = moduleId;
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
