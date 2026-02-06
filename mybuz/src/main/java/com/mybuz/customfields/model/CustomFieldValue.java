package com.mybuz.customfields.model;

import jakarta.persistence.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "custom_field_values", indexes = {
    @Index(name = "idx_custom_field_values_entity", columnList = "entity_type, entity_id"),
    @Index(name = "idx_custom_field_values_field", columnList = "custom_field_id")
})
public class CustomFieldValue {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @Column(name = "custom_field_id", nullable = false)
    private UUID customFieldId;
    
    @Column(name = "entity_type", nullable = false, length = 100)
    private String entityType;
    
    @Column(name = "entity_id", nullable = false)
    private UUID entityId;
    
    @Column(name = "text_value", columnDefinition = "TEXT")
    private String textValue;
    
    @Column(name = "number_value")
    private Double numberValue;
    
    @Column(name = "boolean_value")
    private Boolean booleanValue;
    
    @Column(name = "date_value")
    private java.time.LocalDate dateValue;
    
    @Column(name = "datetime_value")
    private LocalDateTime datetimeValue;
    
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
    
    public UUID getCustomFieldId() {
        return customFieldId;
    }
    
    public void setCustomFieldId(UUID customFieldId) {
        this.customFieldId = customFieldId;
    }
    
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public UUID getEntityId() {
        return entityId;
    }
    
    public void setEntityId(UUID entityId) {
        this.entityId = entityId;
    }
    
    public String getTextValue() {
        return textValue;
    }
    
    public void setTextValue(String textValue) {
        this.textValue = textValue;
    }
    
    public Double getNumberValue() {
        return numberValue;
    }
    
    public void setNumberValue(Double numberValue) {
        this.numberValue = numberValue;
    }
    
    public Boolean getBooleanValue() {
        return booleanValue;
    }
    
    public void setBooleanValue(Boolean booleanValue) {
        this.booleanValue = booleanValue;
    }
    
    public java.time.LocalDate getDateValue() {
        return dateValue;
    }
    
    public void setDateValue(java.time.LocalDate dateValue) {
        this.dateValue = dateValue;
    }
    
    public LocalDateTime getDatetimeValue() {
        return datetimeValue;
    }
    
    public void setDatetimeValue(LocalDateTime datetimeValue) {
        this.datetimeValue = datetimeValue;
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
    
    // Helper method to get value based on field type
    public Object getValue() {
        if (textValue != null) return textValue;
        if (numberValue != null) return numberValue;
        if (booleanValue != null) return booleanValue;
        if (dateValue != null) return dateValue;
        if (datetimeValue != null) return datetimeValue;
        return null;
    }
    
    // Helper method to set value based on field type
    public void setValue(Object value) {
        if (value == null) {
            this.textValue = null;
            this.numberValue = null;
            this.booleanValue = null;
            this.dateValue = null;
            this.datetimeValue = null;
            return;
        }
        
        if (value instanceof String) {
            this.textValue = (String) value;
        } else if (value instanceof Number) {
            this.numberValue = ((Number) value).doubleValue();
        } else if (value instanceof Boolean) {
            this.booleanValue = (Boolean) value;
        } else if (value instanceof java.time.LocalDate) {
            this.dateValue = (java.time.LocalDate) value;
        } else if (value instanceof LocalDateTime) {
            this.datetimeValue = (LocalDateTime) value;
        } else {
            this.textValue = value.toString();
        }
    }
}

