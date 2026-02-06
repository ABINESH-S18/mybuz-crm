package com.mybuz.theme.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.theme.dto.ThemeDTO;
import com.mybuz.theme.dto.UserThemeDTO;
import com.mybuz.theme.model.Theme;
import com.mybuz.theme.model.UserTheme;
import com.mybuz.theme.repository.ThemeRepository;
import com.mybuz.theme.repository.UserThemeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ThemeService {
    
    @Autowired
    private ThemeRepository themeRepository;
    
    @Autowired
    private UserThemeRepository userThemeRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    public List<ThemeDTO> getAllThemes() {
        return themeRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<ThemeDTO> getActiveThemes() {
        return themeRepository.findByIsActiveTrueOrderByNameAsc()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public ThemeDTO getThemeById(UUID id) {
        return themeRepository.findById(id)
                .map(this::toDTO)
                .orElse(null);
    }
    
    public ThemeDTO createTheme(ThemeDTO dto) {
        Theme theme = toEntity(dto);
        theme = themeRepository.save(theme);
        return toDTO(theme);
    }
    
    public ThemeDTO updateTheme(UUID id, ThemeDTO dto) {
        return themeRepository.findById(id).map(existing -> {
            if (existing.getIsSystem() && dto.getIsSystem() != null && !dto.getIsSystem()) {
                throw new RuntimeException("Cannot change system theme status");
            }
            
            existing.setName(dto.getName());
            existing.setDescription(dto.getDescription());
            existing.setIsActive(dto.getIsActive());
            existing.setPrimaryColor(dto.getPrimaryColor());
            existing.setSecondaryColor(dto.getSecondaryColor());
            existing.setAccentColor(dto.getAccentColor());
            existing.setBackgroundColor(dto.getBackgroundColor());
            existing.setTextColor(dto.getTextColor());
            existing.setBorderColor(dto.getBorderColor());
            existing.setFontFamily(dto.getFontFamily());
            existing.setFontSize(dto.getFontSize());
            existing.setBorderRadius(dto.getBorderRadius());
            existing.setSpacingUnit(dto.getSpacingUnit());
            existing.setLogoUrl(dto.getLogoUrl());
            existing.setFaviconUrl(dto.getFaviconUrl());
            existing.setCustomCss(dto.getCustomCss());
            
            existing = themeRepository.save(existing);
            return toDTO(existing);
        }).orElse(null);
    }
    
    public void deleteTheme(UUID id) {
        themeRepository.findById(id).ifPresent(theme -> {
            if (theme.getIsSystem()) {
                throw new RuntimeException("Cannot delete system theme");
            }
            themeRepository.deleteById(id);
        });
    }
    
    public UserThemeDTO getUserTheme(String userId) {
        return userThemeRepository.findByUserId(userId)
                .map(this::userThemeToDTO)
                .orElse(null);
    }
    
    public UserThemeDTO setUserTheme(String userId, UUID themeId, Map<String, Object> customOverrides) {
        UserTheme userTheme = userThemeRepository.findByUserId(userId)
                .orElse(new UserTheme());
        
        userTheme.setUserId(userId);
        userTheme.setThemeId(themeId);
        try {
            userTheme.setCustomOverrides(customOverrides != null 
                ? objectMapper.writeValueAsString(customOverrides) 
                : null);
        } catch (Exception e) {
            // Ignore
        }
        
        userTheme = userThemeRepository.save(userTheme);
        return userThemeToDTO(userTheme);
    }
    
    private ThemeDTO toDTO(Theme theme) {
        ThemeDTO dto = new ThemeDTO();
        dto.setId(theme.getId());
        dto.setName(theme.getName());
        dto.setDescription(theme.getDescription());
        dto.setIsSystem(theme.getIsSystem());
        dto.setIsActive(theme.getIsActive());
        dto.setPrimaryColor(theme.getPrimaryColor());
        dto.setSecondaryColor(theme.getSecondaryColor());
        dto.setAccentColor(theme.getAccentColor());
        dto.setBackgroundColor(theme.getBackgroundColor());
        dto.setTextColor(theme.getTextColor());
        dto.setBorderColor(theme.getBorderColor());
        dto.setFontFamily(theme.getFontFamily());
        dto.setFontSize(theme.getFontSize());
        dto.setBorderRadius(theme.getBorderRadius());
        dto.setSpacingUnit(theme.getSpacingUnit());
        dto.setLogoUrl(theme.getLogoUrl());
        dto.setFaviconUrl(theme.getFaviconUrl());
        dto.setCustomCss(theme.getCustomCss());
        dto.setCreatedBy(theme.getCreatedBy());
        dto.setCreatedAt(theme.getCreatedAt());
        dto.setUpdatedAt(theme.getUpdatedAt());
        return dto;
    }
    
    private Theme toEntity(ThemeDTO dto) {
        Theme theme = new Theme();
        theme.setName(dto.getName());
        theme.setDescription(dto.getDescription());
        theme.setIsSystem(dto.getIsSystem() != null ? dto.getIsSystem() : false);
        theme.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        theme.setPrimaryColor(dto.getPrimaryColor() != null ? dto.getPrimaryColor() : "#3498db");
        theme.setSecondaryColor(dto.getSecondaryColor() != null ? dto.getSecondaryColor() : "#2ecc71");
        theme.setAccentColor(dto.getAccentColor() != null ? dto.getAccentColor() : "#e74c3c");
        theme.setBackgroundColor(dto.getBackgroundColor() != null ? dto.getBackgroundColor() : "#ffffff");
        theme.setTextColor(dto.getTextColor() != null ? dto.getTextColor() : "#333333");
        theme.setBorderColor(dto.getBorderColor() != null ? dto.getBorderColor() : "#e0e0e0");
        theme.setFontFamily(dto.getFontFamily() != null ? dto.getFontFamily() : "Arial, sans-serif");
        theme.setFontSize(dto.getFontSize() != null ? dto.getFontSize() : "14px");
        theme.setBorderRadius(dto.getBorderRadius() != null ? dto.getBorderRadius() : "4px");
        theme.setSpacingUnit(dto.getSpacingUnit() != null ? dto.getSpacingUnit() : "8px");
        theme.setLogoUrl(dto.getLogoUrl());
        theme.setFaviconUrl(dto.getFaviconUrl());
        theme.setCustomCss(dto.getCustomCss());
        theme.setCreatedBy(dto.getCreatedBy());
        return theme;
    }
    
    private UserThemeDTO userThemeToDTO(UserTheme userTheme) {
        UserThemeDTO dto = new UserThemeDTO();
        dto.setId(userTheme.getId());
        dto.setUserId(userTheme.getUserId());
        dto.setThemeId(userTheme.getThemeId());
        try {
            if (userTheme.getCustomOverrides() != null) {
                dto.setCustomOverrides(objectMapper.readValue(userTheme.getCustomOverrides(), new TypeReference<Map<String, Object>>() {}));
            }
        } catch (Exception e) {
            // Ignore
        }
        dto.setCreatedAt(userTheme.getCreatedAt());
        dto.setUpdatedAt(userTheme.getUpdatedAt());
        
        // Load theme data
        themeRepository.findById(userTheme.getThemeId())
                .ifPresent(theme -> dto.setTheme(toDTO(theme)));
        
        return dto;
    }
}

