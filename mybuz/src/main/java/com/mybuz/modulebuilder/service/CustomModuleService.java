package com.mybuz.modulebuilder.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.modulebuilder.dto.CustomFieldDTO;
import com.mybuz.modulebuilder.dto.CustomModuleDTO;
import com.mybuz.modulebuilder.model.CustomField;
import com.mybuz.modulebuilder.model.CustomModule;
import com.mybuz.modulebuilder.repository.CustomFieldRepository;
import com.mybuz.modulebuilder.repository.CustomModuleRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class CustomModuleService {
    
    @Autowired
    private CustomModuleRepository moduleRepository;
    
    @Autowired
    private CustomFieldRepository fieldRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    public List<CustomModuleDTO> getAllModules() {
        return moduleRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<CustomModuleDTO> getActiveModules() {
        return moduleRepository.findByIsActiveTrueOrderByMenuOrderAsc()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public CustomModuleDTO getModuleById(UUID id) {
        return moduleRepository.findById(id)
                .map(this::toDTO)
                .orElse(null);
    }
    
    public CustomModuleDTO createModule(CustomModuleDTO dto) {
        // Check if module name already exists
        if (moduleRepository.findByModuleName(dto.getModuleName()).isPresent()) {
            throw new RuntimeException("Module name already exists");
        }
        
        CustomModule module = toEntity(dto);
       moduleRepository.save(module);
        
        // Save fields if provided
        if (dto.getFields() != null && !dto.getFields().isEmpty()) {
            List<CustomField> fields = dto.getFields().stream()
                    .map(fDto -> toFieldEntity(fDto, module.getId()))
                    .collect(Collectors.toList());
            fieldRepository.saveAll(fields);
        }
        
        return toDTO(module);
    }
    
    public CustomModuleDTO updateModule(UUID id, CustomModuleDTO dto) {
        return moduleRepository.findById(id).map(existing -> {
            // Don't allow changing module name or table name after creation
            existing.setDisplayName(dto.getDisplayName());
            existing.setDescription(dto.getDescription());
            existing.setIcon(dto.getIcon());
            existing.setMenuLabel(dto.getMenuLabel());
            existing.setMenuOrder(dto.getMenuOrder());
            existing.setHasActivities(dto.getHasActivities());
            existing.setHasNotes(dto.getHasNotes());
            existing.setHasAttachments(dto.getHasAttachments());
            existing.setHasAudit(dto.getHasAudit());
            try {
                if (dto.getModuleConfig() != null) {
                    existing.setModuleConfig(objectMapper.writeValueAsString(dto.getModuleConfig()));
                }
            } catch (Exception e) {
                // Ignore
            }
            
            existing = moduleRepository.save(existing);
            return toDTO(existing);
        }).orElse(null);
    }
    
    public void activateModule(UUID id) {
        moduleRepository.findById(id).ifPresent(module -> {
            if (!module.getIsActive()) {
                // Create database table
                createModuleTable(module);
                module.setIsActive(true);
                moduleRepository.save(module);
            }
        });
    }
    
    public void deactivateModule(UUID id) {
        moduleRepository.findById(id).ifPresent(module -> {
            if (module.getIsActive()) {
                module.setIsActive(false);
                moduleRepository.save(module);
                // Note: Table is not dropped to preserve data
            }
        });
    }
    
    public void deleteModule(UUID id) {
        moduleRepository.findById(id).ifPresent(module -> {
            if (module.getIsActive()) {
                throw new RuntimeException("Cannot delete active module. Deactivate it first.");
            }
            // Delete fields
            fieldRepository.deleteByModuleId(id);
            // Drop table if exists
            dropModuleTable(module.getTableName());
            moduleRepository.deleteById(id);
        });
    }
    
    private void createModuleTable(CustomModule module) {
        try {
            List<CustomField> fields = fieldRepository.findByModuleIdOrderByDisplayOrderAsc(module.getId());
            
            StringBuilder sql = new StringBuilder();
            sql.append("CREATE TABLE IF NOT EXISTS ").append(module.getTableName()).append(" (");
            sql.append("id UUID PRIMARY KEY DEFAULT gen_random_uuid(), ");
            sql.append("created_by VARCHAR(255), ");
            sql.append("created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, ");
            sql.append("updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP");
            
            for (CustomField field : fields) {
                sql.append(", ").append(field.getFieldName()).append(" ");
                sql.append(getSqlType(field.getFieldType()));
                if (field.getIsRequired()) {
                    sql.append(" NOT NULL");
                }
                if (field.getIsUnique()) {
                    sql.append(" UNIQUE");
                }
            }
            
            sql.append(")");
            
            jdbcTemplate.execute(sql.toString());
        } catch (Exception e) {
            throw new RuntimeException("Failed to create module table", e);
        }
    }
    
    private void dropModuleTable(String tableName) {
        try {
            jdbcTemplate.execute("DROP TABLE IF EXISTS " + tableName);
        } catch (Exception e) {
            // Ignore - table may not exist
        }
    }
    
    private String getSqlType(CustomField.FieldType fieldType) {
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
    
    private CustomModuleDTO toDTO(CustomModule module) {
        CustomModuleDTO dto = new CustomModuleDTO();
        dto.setId(module.getId());
        dto.setModuleName(module.getModuleName());
        dto.setDisplayName(module.getDisplayName());
        dto.setDescription(module.getDescription());
        dto.setTableName(module.getTableName());
        dto.setIsActive(module.getIsActive());
        dto.setIcon(module.getIcon());
        dto.setMenuLabel(module.getMenuLabel());
        dto.setMenuOrder(module.getMenuOrder());
        dto.setHasActivities(module.getHasActivities());
        dto.setHasNotes(module.getHasNotes());
        dto.setHasAttachments(module.getHasAttachments());
        dto.setHasAudit(module.getHasAudit());
        try {
            if (module.getModuleConfig() != null) {
                dto.setModuleConfig(objectMapper.readValue(module.getModuleConfig(), Object.class));
            }
        } catch (Exception e) {
            // Ignore
        }
        dto.setCreatedBy(module.getCreatedBy());
        dto.setCreatedAt(module.getCreatedAt());
        dto.setUpdatedAt(module.getUpdatedAt());
        
        // Load fields
        List<CustomField> fields = fieldRepository.findByModuleIdOrderByDisplayOrderAsc(module.getId());
        dto.setFields(fields.stream()
                .map(this::fieldToDTO)
                .collect(Collectors.toList()));
        
        return dto;
    }
    
    private CustomModule toEntity(CustomModuleDTO dto) {
        CustomModule module = new CustomModule();
        module.setModuleName(dto.getModuleName());
        module.setDisplayName(dto.getDisplayName());
        module.setDescription(dto.getDescription());
        module.setIcon(dto.getIcon());
        module.setMenuLabel(dto.getMenuLabel());
        module.setMenuOrder(dto.getMenuOrder() != null ? dto.getMenuOrder() : 0);
        module.setHasActivities(dto.getHasActivities() != null ? dto.getHasActivities() : true);
        module.setHasNotes(dto.getHasNotes() != null ? dto.getHasNotes() : true);
        module.setHasAttachments(dto.getHasAttachments() != null ? dto.getHasAttachments() : true);
        module.setHasAudit(dto.getHasAudit() != null ? dto.getHasAudit() : true);
        module.setIsActive(false); // Must be activated after creation
        try {
            if (dto.getModuleConfig() != null) {
                module.setModuleConfig(objectMapper.writeValueAsString(dto.getModuleConfig()));
            }
        } catch (Exception e) {
            // Ignore
        }
        module.setCreatedBy(dto.getCreatedBy());
        return module;
    }
    
    private CustomFieldDTO fieldToDTO(CustomField field) {
        CustomFieldDTO dto = new CustomFieldDTO();
        dto.setId(field.getId());
        dto.setModuleId(field.getModuleId());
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
        return dto;
    }
    
    private CustomField toFieldEntity(CustomFieldDTO dto, UUID moduleId) {
        CustomField field = new CustomField();
        field.setModuleId(moduleId);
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
        return field;
    }
}

