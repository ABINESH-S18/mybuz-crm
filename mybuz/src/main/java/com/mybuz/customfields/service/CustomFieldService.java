package com.mybuz.customfields.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.customfields.dto.CustomFieldDTO;
import com.mybuz.customfields.model.CustomField;
import com.mybuz.customfields.model.CustomFieldValue;
import com.mybuz.customfields.repository.CustomFieldRepository;
import com.mybuz.customfields.repository.CustomFieldValueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service("customFieldsCustomFieldService")
@Transactional
public class CustomFieldService {

    @Autowired
    private CustomFieldRepository customFieldRepository;

    @Autowired
    private CustomFieldValueRepository customFieldValueRepository;

    @Autowired
    private ObjectMapper objectMapper;

    public List<CustomFieldDTO> getFieldsByEntityType(String entityType) {
        return customFieldRepository.findByEntityTypeAndIsActiveTrueOrderByDisplayOrderAsc(entityType)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public Optional<CustomFieldDTO> getFieldById(UUID id) {
        return customFieldRepository.findById(id)
                .map(this::toDTO);
    }

    public CustomFieldDTO createField(CustomFieldDTO dto) {
        // Check if field name already exists for this entity type
        if (customFieldRepository.existsByFieldNameAndEntityType(dto.getFieldName(), dto.getEntityType())) {
            throw new IllegalArgumentException("Field name already exists for this entity type");
        }

        CustomField field = toEntity(dto);
        field = customFieldRepository.save(field);
        return toDTO(field);
    }

    public Optional<CustomFieldDTO> updateField(UUID id, CustomFieldDTO dto) {
        return customFieldRepository.findById(id).map(existing -> {
            // Check if field name is being changed and if it conflicts
            if (!existing.getFieldName().equals(dto.getFieldName())) {
                if (customFieldRepository.existsByFieldNameAndEntityType(dto.getFieldName(), dto.getEntityType())) {
                    throw new IllegalArgumentException("Field name already exists for this entity type");
                }
            }

            existing.setFieldLabel(dto.getFieldLabel());
            existing.setFieldType(dto.getFieldType());
            existing.setFieldHelpText(dto.getFieldHelpText());
            existing.setIsRequired(dto.getIsRequired());
            existing.setIsUnique(dto.getIsUnique());
            existing.setDefaultValue(dto.getDefaultValue());
            existing.setValidationRule(dto.getValidationRule());
            existing.setOptions(dto.getOptions());
            existing.setDisplayOrder(dto.getDisplayOrder());
            existing.setIsActive(dto.getIsActive());
            existing.setIsSearchable(dto.getIsSearchable());
            existing.setIsAuditable(dto.getIsAuditable());

            existing = customFieldRepository.save(existing);
            return toDTO(existing);
        });
    }

    public void deleteField(UUID id) {
        CustomField field = customFieldRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Field not found"));

        // Delete all values for this field
        customFieldValueRepository.deleteByCustomFieldId(id);

        // Delete the field
        customFieldRepository.delete(field);
    }

    public Map<UUID, Object> getFieldValues(String entityType, UUID entityId) {
        List<CustomFieldValue> values = customFieldValueRepository.findByEntityTypeAndEntityId(entityType, entityId);
        Map<UUID, Object> result = new HashMap<>();

        for (CustomFieldValue value : values) {
            result.put(value.getCustomFieldId(), value.getValue());
        }

        return result;
    }

    public void saveFieldValues(String entityType, UUID entityId, Map<UUID, Object> fieldValues) {
        for (Map.Entry<UUID, Object> entry : fieldValues.entrySet()) {
            UUID fieldId = entry.getKey();
            Object value = entry.getValue();

            CustomField field = customFieldRepository.findById(fieldId)
                    .orElseThrow(() -> new IllegalArgumentException("Custom field not found: " + fieldId));

            // Validate value based on field type
            validateValue(field, value);

            // Check uniqueness if required
            if (field.getIsUnique() && value != null) {
                checkUniqueness(field, entityId, value);
            }

            // Save or update value
            Optional<CustomFieldValue> existing = customFieldValueRepository
                    .findByCustomFieldIdAndEntityTypeAndEntityId(fieldId, entityType, entityId);

            CustomFieldValue fieldValue;
            if (existing.isPresent()) {
                fieldValue = existing.get();
            } else {
                fieldValue = new CustomFieldValue();
                fieldValue.setCustomFieldId(fieldId);
                fieldValue.setEntityType(entityType);
                fieldValue.setEntityId(entityId);
            }

            // Set value based on field type
            setValueByType(fieldValue, field.getFieldType(), value);

            customFieldValueRepository.save(fieldValue);
        }
    }

    public void deleteFieldValues(String entityType, UUID entityId) {
        customFieldValueRepository.deleteByEntityTypeAndEntityId(entityType, entityId);
    }

    private void validateValue(CustomField field, Object value) {
        if (field.getIsRequired() && (value == null || value.toString().trim().isEmpty())) {
            throw new IllegalArgumentException("Field " + field.getFieldLabel() + " is required");
        }

        if (value == null)
            return;

        switch (field.getFieldType()) {
            case NUMBER:
            case DECIMAL:
            case CURRENCY:
            case PERCENT:
                if (!(value instanceof Number)) {
                    try {
                        Double.parseDouble(value.toString());
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Field " + field.getFieldLabel() + " must be a number");
                    }
                }
                break;
            case BOOLEAN:
                if (!(value instanceof Boolean)) {
                    throw new IllegalArgumentException("Field " + field.getFieldLabel() + " must be a boolean");
                }
                break;
            case DATE:
                if (!(value instanceof LocalDate || value instanceof String)) {
                    throw new IllegalArgumentException("Field " + field.getFieldLabel() + " must be a date");
                }
                break;
            case DATETIME:
                if (!(value instanceof LocalDateTime || value instanceof String)) {
                    throw new IllegalArgumentException("Field " + field.getFieldLabel() + " must be a datetime");
                }
                break;
            case EMAIL:
                if (!value.toString().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                    throw new IllegalArgumentException("Field " + field.getFieldLabel() + " must be a valid email");
                }
                break;
            case URL:
                if (!value.toString().matches("^https?://.+")) {
                    throw new IllegalArgumentException("Field " + field.getFieldLabel() + " must be a valid URL");
                }
                break;
        }
    }

    private void checkUniqueness(CustomField field, UUID currentEntityId, Object value) {
        // This would need to be implemented based on business requirements
        // For now, we'll skip the uniqueness check as it requires more complex queries
    }

    private void setValueByType(CustomFieldValue fieldValue, CustomField.FieldType fieldType, Object value) {
        if (value == null) {
            fieldValue.setTextValue(null);
            fieldValue.setNumberValue(null);
            fieldValue.setBooleanValue(null);
            fieldValue.setDateValue(null);
            fieldValue.setDatetimeValue(null);
            return;
        }

        switch (fieldType) {
            case TEXT:
            case TEXTAREA:
            case DROPDOWN:
            case MULTISELECT:
            case URL:
            case EMAIL:
            case PHONE:
            case FILE:
            case IMAGE:
                fieldValue.setTextValue(value.toString());
                break;
            case NUMBER:
            case DECIMAL:
            case CURRENCY:
            case PERCENT:
                if (value instanceof Number) {
                    fieldValue.setNumberValue(((Number) value).doubleValue());
                } else {
                    fieldValue.setNumberValue(Double.parseDouble(value.toString()));
                }
                break;
            case BOOLEAN:
                if (value instanceof Boolean) {
                    fieldValue.setBooleanValue((Boolean) value);
                } else {
                    fieldValue.setBooleanValue(Boolean.parseBoolean(value.toString()));
                }
                break;
            case DATE:
                if (value instanceof LocalDate) {
                    fieldValue.setDateValue((LocalDate) value);
                } else {
                    fieldValue.setDateValue(LocalDate.parse(value.toString()));
                }
                break;
            case DATETIME:
                if (value instanceof LocalDateTime) {
                    fieldValue.setDatetimeValue((LocalDateTime) value);
                } else {
                    fieldValue.setDatetimeValue(LocalDateTime.parse(value.toString()));
                }
                break;
        }
    }

    private CustomFieldDTO toDTO(CustomField field) {
        CustomFieldDTO dto = new CustomFieldDTO();
        dto.setId(field.getId());
        dto.setFieldName(field.getFieldName());
        dto.setFieldLabel(field.getFieldLabel());
        dto.setEntityType(field.getEntityType());
        dto.setFieldType(field.getFieldType());
        dto.setFieldHelpText(field.getFieldHelpText());
        dto.setIsRequired(field.getIsRequired());
        dto.setIsUnique(field.getIsUnique());
        dto.setDefaultValue(field.getDefaultValue());
        dto.setValidationRule(field.getValidationRule());
        dto.setOptions(field.getOptions());
        dto.setDisplayOrder(field.getDisplayOrder());
        dto.setIsActive(field.getIsActive());
        dto.setIsSearchable(field.getIsSearchable());
        dto.setIsAuditable(field.getIsAuditable());
        dto.setCreatedBy(field.getCreatedBy());
        dto.setCreatedAt(field.getCreatedAt());
        dto.setUpdatedAt(field.getUpdatedAt());
        return dto;
    }

    private CustomField toEntity(CustomFieldDTO dto) {
        CustomField field = new CustomField();
        field.setFieldName(dto.getFieldName());
        field.setFieldLabel(dto.getFieldLabel());
        field.setEntityType(dto.getEntityType());
        field.setFieldType(dto.getFieldType());
        field.setFieldHelpText(dto.getFieldHelpText());
        field.setIsRequired(dto.getIsRequired());
        field.setIsUnique(dto.getIsUnique());
        field.setDefaultValue(dto.getDefaultValue());
        field.setValidationRule(dto.getValidationRule());
        field.setOptions(dto.getOptions());
        field.setDisplayOrder(dto.getDisplayOrder());
        field.setIsActive(dto.getIsActive());
        field.setIsSearchable(dto.getIsSearchable());
        field.setIsAuditable(dto.getIsAuditable());
        field.setCreatedBy(dto.getCreatedBy());
        return field;
    }
}
