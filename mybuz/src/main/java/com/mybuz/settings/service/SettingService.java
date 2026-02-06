package com.mybuz.settings.service;

import com.mybuz.settings.dto.SettingDTO;
import com.mybuz.settings.model.Setting;
import com.mybuz.settings.repository.SettingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class SettingService {
    
    @Autowired
    private SettingRepository settingRepository;
    
    public List<SettingDTO> findAll() {
        return settingRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Cacheable(value = "settings", key = "#category")
    public List<SettingDTO> findByCategory(String category) {
        return settingRepository.findByCategory(category).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Cacheable(value = "settings", key = "'public'")
    public List<SettingDTO> findPublicSettings() {
        return settingRepository.findPublicSettings().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<String> getCategories() {
        return settingRepository.findDistinctCategories();
    }
    
    public List<SettingDTO> findByGroupName(String groupName) {
        return settingRepository.findByGroupName(groupName).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<SettingDTO> search(String searchTerm) {
        return settingRepository.searchSettings(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<SettingDTO> findById(UUID id) {
        return settingRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }
    
    @Cacheable(value = "settings", key = "#category + '_' + #key")
    public Optional<SettingDTO> findByCategoryAndKey(String category, String key) {
        return settingRepository.findByCategoryAndKey(category, key)
                .map(this::convertToDTO);
    }
    
    public String getSettingValue(String category, String key, String defaultValue) {
        return findByCategoryAndKey(category, key)
                .map(SettingDTO::getValue)
                .orElse(defaultValue);
    }
    
    public Map<String, String> getSettingsByCategory(String category) {
        List<SettingDTO> settings = findByCategory(category);
        Map<String, String> result = new HashMap<>();
        for (SettingDTO setting : settings) {
            result.put(setting.getKey(), setting.getValue());
        }
        return result;
    }
    
    @CacheEvict(value = "settings", allEntries = true)
    public SettingDTO create(SettingDTO settingDTO) {
        // Check if setting already exists
        Optional<Setting> existing = settingRepository.findByCategoryAndKey(
            settingDTO.getCategory(), 
            settingDTO.getKey()
        );
        
        if (existing.isPresent() && existing.get().getDeletedAt() == null) {
            throw new RuntimeException("Setting already exists for category: " + 
                settingDTO.getCategory() + ", key: " + settingDTO.getKey());
        }
        
        Setting setting = convertToEntity(settingDTO);
        setting = settingRepository.save(setting);
        return convertToDTO(setting);
    }
    
    @CacheEvict(value = "settings", allEntries = true)
    public Optional<SettingDTO> update(UUID id, SettingDTO settingDTO) {
        return settingRepository.findByIdAndDeletedAtIsNull(id).map(setting -> {
            if (setting.getIsReadonly()) {
                throw new RuntimeException("Setting is readonly and cannot be updated");
            }
            
            updateEntityFromDTO(setting, settingDTO);
            setting = settingRepository.save(setting);
            return convertToDTO(setting);
        });
    }
    
    @CacheEvict(value = "settings", allEntries = true)
    public Optional<SettingDTO> updateByCategoryAndKey(String category, String key, String value) {
        return settingRepository.findByCategoryAndKey(category, key).map(setting -> {
            if (setting.getIsReadonly()) {
                throw new RuntimeException("Setting is readonly and cannot be updated");
            }
            
            setting.setValue(value);
            setting = settingRepository.save(setting);
            return convertToDTO(setting);
        });
    }
    
    @CacheEvict(value = "settings", allEntries = true)
    public boolean delete(UUID id) {
        return settingRepository.findByIdAndDeletedAtIsNull(id).map(setting -> {
            if (setting.getIsReadonly()) {
                throw new RuntimeException("Setting is readonly and cannot be deleted");
            }
            
            setting.setDeletedAt(LocalDateTime.now());
            settingRepository.save(setting);
            return true;
        }).orElse(false);
    }
    
    @CacheEvict(value = "settings", allEntries = true)
    public void bulkUpdate(Map<String, Map<String, String>> settingsByCategory) {
        for (Map.Entry<String, Map<String, String>> categoryEntry : settingsByCategory.entrySet()) {
            String category = categoryEntry.getKey();
            Map<String, String> settings = categoryEntry.getValue();
            
            for (Map.Entry<String, String> settingEntry : settings.entrySet()) {
                String key = settingEntry.getKey();
                String value = settingEntry.getValue();
                
                updateByCategoryAndKey(category, key, value);
            }
        }
    }
    
    private SettingDTO convertToDTO(Setting setting) {
        SettingDTO dto = new SettingDTO();
        dto.setId(setting.getId().toString());
        dto.setCategory(setting.getCategory());
        dto.setKey(setting.getKey());
        dto.setValue(setting.getValue());
        dto.setDescription(setting.getDescription());
        dto.setDataType(setting.getDataType());
        dto.setIsEncrypted(setting.getIsEncrypted());
        dto.setIsPublic(setting.getIsPublic());
        dto.setIsReadonly(setting.getIsReadonly());
        dto.setValidationRule(setting.getValidationRule());
        dto.setDefaultValue(setting.getDefaultValue());
        dto.setGroupName(setting.getGroupName());
        dto.setSortOrder(setting.getSortOrder());
        dto.setCreatedAt(setting.getCreatedAt());
        dto.setUpdatedAt(setting.getUpdatedAt());
        return dto;
    }
    
    private Setting convertToEntity(SettingDTO dto) {
        Setting setting = new Setting();
        updateEntityFromDTO(setting, dto);
        return setting;
    }
    
    private void updateEntityFromDTO(Setting setting, SettingDTO dto) {
        if (dto.getCategory() != null) setting.setCategory(dto.getCategory());
        if (dto.getKey() != null) setting.setKey(dto.getKey());
        if (dto.getValue() != null) setting.setValue(dto.getValue());
        if (dto.getDescription() != null) setting.setDescription(dto.getDescription());
        if (dto.getDataType() != null) setting.setDataType(dto.getDataType());
        if (dto.getIsEncrypted() != null) setting.setIsEncrypted(dto.getIsEncrypted());
        if (dto.getIsPublic() != null) setting.setIsPublic(dto.getIsPublic());
        if (dto.getIsReadonly() != null) setting.setIsReadonly(dto.getIsReadonly());
        if (dto.getValidationRule() != null) setting.setValidationRule(dto.getValidationRule());
        if (dto.getDefaultValue() != null) setting.setDefaultValue(dto.getDefaultValue());
        if (dto.getGroupName() != null) setting.setGroupName(dto.getGroupName());
        if (dto.getSortOrder() != null) setting.setSortOrder(dto.getSortOrder());
    }
}

