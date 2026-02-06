package com.mybuz.i18n.service;

import com.mybuz.i18n.dto.TranslationBundleDTO;
import com.mybuz.i18n.dto.TranslationDTO;
import com.mybuz.i18n.model.Translation;
import com.mybuz.i18n.repository.TranslationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class TranslationService {
    
    @Autowired
    private TranslationRepository translationRepository;
    
    public TranslationBundleDTO getTranslationBundle(String languageCode) {
        List<Translation> translations = translationRepository.findByLanguageCode(languageCode);
        Map<String, String> translationMap = translations.stream()
                .collect(Collectors.toMap(
                    Translation::getTranslationKey,
                    Translation::getTranslationValue,
                    (existing, replacement) -> existing
                ));
        
        TranslationBundleDTO bundle = new TranslationBundleDTO();
        bundle.setLanguageCode(languageCode);
        bundle.setTranslations(translationMap);
        return bundle;
    }
    
    public TranslationBundleDTO getTranslationBundleByModule(String languageCode, String module) {
        List<Translation> translations = translationRepository.findByLanguageCodeAndModule(languageCode, module);
        Map<String, String> translationMap = translations.stream()
                .collect(Collectors.toMap(
                    Translation::getTranslationKey,
                    Translation::getTranslationValue,
                    (existing, replacement) -> existing
                ));
        
        TranslationBundleDTO bundle = new TranslationBundleDTO();
        bundle.setLanguageCode(languageCode);
        bundle.setTranslations(translationMap);
        return bundle;
    }
    
    public List<TranslationDTO> getTranslationsByLanguage(String languageCode) {
        return translationRepository.findByLanguageCode(languageCode)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<TranslationDTO> getTranslationsByLanguageAndModule(String languageCode, String module) {
        return translationRepository.findByLanguageCodeAndModule(languageCode, module)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public TranslationDTO getTranslation(String languageCode, String translationKey) {
        return translationRepository.findByLanguageCodeAndTranslationKey(languageCode, translationKey)
                .map(this::toDTO)
                .orElse(null);
    }
    
    public TranslationDTO createTranslation(TranslationDTO dto) {
        Translation translation = toEntity(dto);
        translation = translationRepository.save(translation);
        return toDTO(translation);
    }
    
    public TranslationDTO updateTranslation(UUID id, TranslationDTO dto) {
        return translationRepository.findById(id).map(existing -> {
            existing.setTranslationValue(dto.getTranslationValue());
            existing.setModule(dto.getModule());
            existing.setContext(dto.getContext());
            existing.setIsVerified(dto.getIsVerified());
            
            existing = translationRepository.save(existing);
            return toDTO(existing);
        }).orElse(null);
    }
    
    public void deleteTranslation(UUID id) {
        translationRepository.deleteById(id);
    }
    
    public void bulkCreateTranslations(String languageCode, Map<String, String> translations, String module) {
        List<Translation> translationList = translations.entrySet().stream()
                .map(entry -> {
                    Translation translation = new Translation();
                    translation.setLanguageCode(languageCode);
                    translation.setTranslationKey(entry.getKey());
                    translation.setTranslationValue(entry.getValue());
                    translation.setModule(module);
                    return translation;
                })
                .collect(Collectors.toList());
        
        translationRepository.saveAll(translationList);
    }
    
    private TranslationDTO toDTO(Translation translation) {
        TranslationDTO dto = new TranslationDTO();
        dto.setId(translation.getId());
        dto.setLanguageCode(translation.getLanguageCode());
        dto.setTranslationKey(translation.getTranslationKey());
        dto.setTranslationValue(translation.getTranslationValue());
        dto.setModule(translation.getModule());
        dto.setContext(translation.getContext());
        dto.setIsVerified(translation.getIsVerified());
        dto.setCreatedBy(translation.getCreatedBy());
        dto.setCreatedAt(translation.getCreatedAt());
        dto.setUpdatedAt(translation.getUpdatedAt());
        return dto;
    }
    
    private Translation toEntity(TranslationDTO dto) {
        Translation translation = new Translation();
        translation.setLanguageCode(dto.getLanguageCode());
        translation.setTranslationKey(dto.getTranslationKey());
        translation.setTranslationValue(dto.getTranslationValue());
        translation.setModule(dto.getModule());
        translation.setContext(dto.getContext());
        translation.setIsVerified(dto.getIsVerified() != null ? dto.getIsVerified() : false);
        translation.setCreatedBy(dto.getCreatedBy());
        return translation;
    }
}

