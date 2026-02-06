package com.mybuz.modulebuilder.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.modulebuilder.dto.CustomFieldDTO;
import com.mybuz.modulebuilder.model.CustomField;
import com.mybuz.modulebuilder.repository.CustomFieldRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("moduleBuilderCustomFieldService")
@Transactional
public class CustomFieldService {
    
    @Autowired
    private CustomFieldRepository fieldRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    public List<CustomFieldDTO> getFieldsByModule(UUID moduleId) {
        return fieldRepository.findByModuleIdOrderByDisplayOrderAsc(moduleId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public CustomFieldDTO createField(CustomFieldDTO dto) {
        CustomField field = toEntity(dto);
        field = fieldRepository.save(field);
        return toDTO(field);
    }
    
    public CustomFieldDTO updateField(UUID id, CustomFieldDTO dto) {
        return fieldRepository.findById(id).map(existing -> {
            existing.setFieldLabel(dto.getFieldLabel());
            existing.setFieldType(dto.getFieldType());
            existing.setIsRequired(dto.getIsRequired());
            existing.setIsUnique(dto.getIsUnique());
            existing.setDefaultValue(dto.getDefaultValue());
            existing.setDisplayOrder(dto.getDisplayOrder());
            existing.setHelpText(dto.getHelpText());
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
            existing.setIsSearchable(dto.getIsSearchable());
            existing.setIsListView(dto.getIsListView());
            existing.setIsDetailView(dto.getIsDetailView());
            
            existing = fieldRepository.save(existing);
            return toDTO(existing);
        }).orElse(null);
    }
    
    public void deleteField(UUID id) {
        fieldRepository.deleteById(id);
    }
    
    private CustomFieldDTO toDTO(CustomField field) {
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
    
    private CustomField toEntity(CustomFieldDTO dto) {
        CustomField field = new CustomField();
        field.setModuleId(dto.getModuleId());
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

