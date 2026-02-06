package com.mybuz.dynamicfields.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.dynamicfields.dto.DynamicFieldDTO;
import com.mybuz.dynamicfields.model.DynamicField;
import com.mybuz.dynamicfields.repository.DynamicFieldRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class DynamicFieldService {
    
    @Autowired
    private DynamicFieldRepository fieldRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    private static final String[] STANDARD_ENTITIES = {
        "Account", "Contact", "Lead", "Opportunity", "Case", 
        "Product", "Quote", "Invoice", "Campaign"
    };
    
    public List<DynamicFieldDTO> getFieldsByEntity(String entityType) {
        return fieldRepository.findByEntityTypeOrderByDisplayOrderAsc(entityType)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<DynamicFieldDTO> getActiveFieldsByEntity(String entityType) {
        return fieldRepository.findByEntityTypeAndIsActiveTrueOrderByDisplayOrderAsc(entityType)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public DynamicFieldDTO getFieldById(UUID id) {
        return fieldRepository.findById(id)
                .map(this::toDTO)
                .orElse(null);
    }
    
    public DynamicFieldDTO createField(DynamicFieldDTO dto) {
        // Validate entity type
        if (!isStandardEntity(dto.getEntityType())) {
            throw new RuntimeException("Entity type must be a standard entity");
        }
        
        // Check if field already exists
        if (fieldRepository.existsByEntityTypeAndFieldName(dto.getEntityType(), dto.getFieldName())) {
            throw new RuntimeException("Field already exists for this entity");
        }
        
        DynamicField field = toEntity(dto);
        field = fieldRepository.save(field);
        
        // Add column to table
        try {
            addColumnToTable(field);
            field.setColumnAdded(true);
            field = fieldRepository.save(field);
        } catch (Exception e) {
            throw new RuntimeException("Failed to add column to table: " + e.getMessage());
        }
        
        return toDTO(field);
    }
    
    public DynamicFieldDTO updateField(UUID id, DynamicFieldDTO dto) {
        return fieldRepository.findById(id).map(existing -> {
            // Don't allow changing entity type or field name
            if (!existing.getEntityType().equals(dto.getEntityType()) || 
                !existing.getFieldName().equals(dto.getFieldName())) {
                throw new RuntimeException("Cannot change entity type or field name");
            }
            
            existing.setFieldLabel(dto.getFieldLabel());
            existing.setIsRequired(dto.getIsRequired());
            existing.setIsUnique(dto.getIsUnique());
            existing.setDefaultValue(dto.getDefaultValue());
            existing.setDisplayOrder(dto.getDisplayOrder());
            existing.setHelpText(dto.getHelpText());
            existing.setIsSearchable(dto.getIsSearchable());
            existing.setIsListView(dto.getIsListView());
            existing.setIsDetailView(dto.getIsDetailView());
            existing.setIsActive(dto.getIsActive());
            
            try {
                if (dto.getValidationRules() != null) {
                    existing.setValidationRules(objectMapper.writeValueAsString(dto.getValidationRules()));
                }
                if (dto.getOptions() != null) {
                    existing.setOptions(objectMapper.writeValueAsString(dto.getOptions()));
                }
            } catch (Exception e) {
                // Ignore
            }
            
            existing = fieldRepository.save(existing);
            return toDTO(existing);
        }).orElse(null);
    }
    
    public void deleteField(UUID id) {
        fieldRepository.findById(id).ifPresent(field -> {
            // Don't drop column - preserve data
            // Just mark as inactive
            field.setIsActive(false);
            fieldRepository.save(field);
        });
    }
    
    public void activateField(UUID id) {
        fieldRepository.findById(id).ifPresent(field -> {
            field.setIsActive(true);
            fieldRepository.save(field);
        });
    }
    
    public void deactivateField(UUID id) {
        fieldRepository.findById(id).ifPresent(field -> {
            field.setIsActive(false);
            fieldRepository.save(field);
        });
    }
    
    private boolean isStandardEntity(String entityType) {
        for (String entity : STANDARD_ENTITIES) {
            if (entity.equalsIgnoreCase(entityType)) {
                return true;
            }
        }
        return false;
    }
    
    private void addColumnToTable(DynamicField field) {
        String tableName = getTableName(field.getEntityType());
        String columnName = field.getFieldName();
        String sqlType = getSqlType(field.getFieldType());
        
        StringBuilder sql = new StringBuilder();
        sql.append("ALTER TABLE ").append(tableName).append(" ");
        sql.append("ADD COLUMN ").append(columnName).append(" ").append(sqlType);
        
        if (field.getIsRequired()) {
            sql.append(" NOT NULL");
        }
        
        if (field.getDefaultValue() != null && !field.getDefaultValue().isEmpty()) {
            sql.append(" DEFAULT ");
            if (field.getFieldType() == DynamicField.FieldType.TEXT || 
                field.getFieldType() == DynamicField.FieldType.TEXTAREA ||
                field.getFieldType() == DynamicField.FieldType.EMAIL ||
                field.getFieldType() == DynamicField.FieldType.URL ||
                field.getFieldType() == DynamicField.FieldType.PHONE) {
                sql.append("'").append(field.getDefaultValue()).append("'");
            } else {
                sql.append(field.getDefaultValue());
            }
        }
        
        if (field.getIsUnique()) {
            // Add unique constraint separately
            String uniqueSql = "ALTER TABLE " + tableName + 
                              " ADD CONSTRAINT " + tableName + "_" + columnName + "_unique UNIQUE (" + columnName + ")";
            try {
                jdbcTemplate.execute(uniqueSql);
            } catch (Exception e) {
                // Constraint might already exist
            }
        }
        
        jdbcTemplate.execute(sql.toString());
    }
    
    private String getTableName(String entityType) {
        return entityType.toLowerCase() + "s"; // e.g., Account -> accounts
    }
    
    private String getSqlType(DynamicField.FieldType fieldType) {
        switch (fieldType) {
            case TEXT:
            case TEXTAREA:
            case URL:
            case EMAIL:
            case PHONE:
                return "VARCHAR(500)";
            case NUMBER:
                return "INTEGER";
            case DECIMAL:
            case CURRENCY:
            case PERCENT:
                return "DECIMAL(10,2)";
            case DATE:
                return "DATE";
            case DATETIME:
                return "TIMESTAMP";
            case BOOLEAN:
                return "BOOLEAN";
            case PICKLIST:
            case MULTISELECT:
                return "VARCHAR(255)";
            default:
                return "VARCHAR(255)";
        }
    }
    
    private DynamicFieldDTO toDTO(DynamicField field) {
        DynamicFieldDTO dto = new DynamicFieldDTO();
        dto.setId(field.getId());
        dto.setEntityType(field.getEntityType());
        dto.setFieldName(field.getFieldName());
        dto.setFieldLabel(field.getFieldLabel());
        dto.setFieldType(field.getFieldType());
        dto.setIsRequired(field.getIsRequired());
        dto.setIsUnique(field.getIsUnique());
        dto.setDefaultValue(field.getDefaultValue());
        dto.setDisplayOrder(field.getDisplayOrder());
        dto.setHelpText(field.getHelpText());
        try {
            if (field.getValidationRules() != null) {
                dto.setValidationRules(objectMapper.readValue(field.getValidationRules(), Object.class));
            }
            if (field.getOptions() != null) {
                dto.setOptions(objectMapper.readValue(field.getOptions(), new TypeReference<List<String>>() {}));
            }
        } catch (Exception e) {
            // Ignore
        }
        dto.setIsSearchable(field.getIsSearchable());
        dto.setIsListView(field.getIsListView());
        dto.setIsDetailView(field.getIsDetailView());
        dto.setIsActive(field.getIsActive());
        dto.setColumnAdded(field.getColumnAdded());
        dto.setCreatedBy(field.getCreatedBy());
        return dto;
    }
    
    private DynamicField toEntity(DynamicFieldDTO dto) {
        DynamicField field = new DynamicField();
        field.setEntityType(dto.getEntityType());
        field.setFieldName(dto.getFieldName());
        field.setFieldLabel(dto.getFieldLabel());
        field.setFieldType(dto.getFieldType());
        field.setIsRequired(dto.getIsRequired() != null ? dto.getIsRequired() : false);
        field.setIsUnique(dto.getIsUnique() != null ? dto.getIsUnique() : false);
        field.setDefaultValue(dto.getDefaultValue());
        field.setDisplayOrder(dto.getDisplayOrder() != null ? dto.getDisplayOrder() : 0);
        field.setHelpText(dto.getHelpText());
        try {
            if (dto.getValidationRules() != null) {
                field.setValidationRules(objectMapper.writeValueAsString(dto.getValidationRules()));
            }
            if (dto.getOptions() != null) {
                field.setOptions(objectMapper.writeValueAsString(dto.getOptions()));
            }
        } catch (Exception e) {
            // Ignore
        }
        field.setIsSearchable(dto.getIsSearchable() != null ? dto.getIsSearchable() : true);
        field.setIsListView(dto.getIsListView() != null ? dto.getIsListView() : true);
        field.setIsDetailView(dto.getIsDetailView() != null ? dto.getIsDetailView() : true);
        field.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        field.setColumnAdded(false);
        field.setCreatedBy(dto.getCreatedBy());
        return field;
    }
}

