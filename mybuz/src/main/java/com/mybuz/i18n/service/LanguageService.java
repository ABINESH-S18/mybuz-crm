package com.mybuz.i18n.service;

import com.mybuz.i18n.dto.LanguageDTO;
import com.mybuz.i18n.model.Language;
import com.mybuz.i18n.repository.LanguageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class LanguageService {
    
    @Autowired
    private LanguageRepository languageRepository;
    
    public List<LanguageDTO> getAllLanguages() {
        return languageRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<LanguageDTO> getActiveLanguages() {
        return languageRepository.findByIsActiveTrueOrderByNameAsc()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public LanguageDTO getLanguageByCode(String code) {
        return languageRepository.findByCode(code)
                .map(this::toDTO)
                .orElse(null);
    }
    
    public LanguageDTO getDefaultLanguage() {
        return languageRepository.findByIsDefaultTrue()
                .map(this::toDTO)
                .orElse(null);
    }
    
    public LanguageDTO createLanguage(LanguageDTO dto) {
        // If this is set as default, unset other defaults
        if (dto.getIsDefault() != null && dto.getIsDefault()) {
            languageRepository.findByIsDefaultTrue().ifPresent(existing -> {
                existing.setIsDefault(false);
                languageRepository.save(existing);
            });
        }
        
        Language language = toEntity(dto);
        language = languageRepository.save(language);
        return toDTO(language);
    }
    
    public LanguageDTO updateLanguage(UUID id, LanguageDTO dto) {
        return languageRepository.findById(id).map(existing -> {
            // If setting as default, unset other defaults
            if (dto.getIsDefault() != null && dto.getIsDefault() && !existing.getIsDefault()) {
                languageRepository.findByIsDefaultTrue().ifPresent(other -> {
                    other.setIsDefault(false);
                    languageRepository.save(other);
                });
            }
            
            existing.setName(dto.getName());
            existing.setNativeName(dto.getNativeName());
            existing.setFlagIcon(dto.getFlagIcon());
            existing.setIsActive(dto.getIsActive());
            existing.setIsDefault(dto.getIsDefault());
            existing.setIsRtl(dto.getIsRtl());
            existing.setDateFormat(dto.getDateFormat());
            existing.setTimeFormat(dto.getTimeFormat());
            existing.setCurrencyCode(dto.getCurrencyCode());
            
            existing = languageRepository.save(existing);
            return toDTO(existing);
        }).orElse(null);
    }
    
    public void deleteLanguage(UUID id) {
        languageRepository.deleteById(id);
    }
    
    private LanguageDTO toDTO(Language language) {
        LanguageDTO dto = new LanguageDTO();
        dto.setId(language.getId());
        dto.setCode(language.getCode());
        dto.setName(language.getName());
        dto.setNativeName(language.getNativeName());
        dto.setFlagIcon(language.getFlagIcon());
        dto.setIsActive(language.getIsActive());
        dto.setIsDefault(language.getIsDefault());
        dto.setIsRtl(language.getIsRtl());
        dto.setDateFormat(language.getDateFormat());
        dto.setTimeFormat(language.getTimeFormat());
        dto.setCurrencyCode(language.getCurrencyCode());
        dto.setCreatedAt(language.getCreatedAt());
        dto.setUpdatedAt(language.getUpdatedAt());
        return dto;
    }
    
    private Language toEntity(LanguageDTO dto) {
        Language language = new Language();
        language.setCode(dto.getCode());
        language.setName(dto.getName());
        language.setNativeName(dto.getNativeName());
        language.setFlagIcon(dto.getFlagIcon());
        language.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        language.setIsDefault(dto.getIsDefault() != null ? dto.getIsDefault() : false);
        language.setIsRtl(dto.getIsRtl() != null ? dto.getIsRtl() : false);
        language.setDateFormat(dto.getDateFormat() != null ? dto.getDateFormat() : "yyyy-MM-dd");
        language.setTimeFormat(dto.getTimeFormat() != null ? dto.getTimeFormat() : "HH:mm:ss");
        language.setCurrencyCode(dto.getCurrencyCode());
        return language;
    }
}

