package com.mybuz.email.service;

import com.mybuz.email.dto.EmailTemplateDTO;
import com.mybuz.email.dto.TemplatePreviewDTO;
import com.mybuz.email.model.EmailTemplate;
import com.mybuz.email.repository.EmailTemplateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Transactional
public class EmailTemplateService {
    
    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{([^}]+)\\}\\}");
    
    @Autowired
    private EmailTemplateRepository emailTemplateRepository;
    
    public List<EmailTemplateDTO> findAll() {
        return emailTemplateRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<EmailTemplateDTO> findById(UUID id) {
        return emailTemplateRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }
    
    public List<EmailTemplateDTO> findByCategory(String category) {
        return emailTemplateRepository.findByCategoryAndDeletedAtIsNull(category).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<EmailTemplateDTO> findByRelatedModule(String relatedModule) {
        return emailTemplateRepository.findByRelatedModuleAndDeletedAtIsNull(relatedModule).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<EmailTemplateDTO> findActive() {
        return emailTemplateRepository.findByIsActiveTrueAndDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<EmailTemplateDTO> search(String searchTerm) {
        return emailTemplateRepository.searchTemplates(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public EmailTemplateDTO create(EmailTemplateDTO templateDTO) {
        EmailTemplate template = convertToEntity(templateDTO);
        template = emailTemplateRepository.save(template);
        return convertToDTO(template);
    }
    
    public Optional<EmailTemplateDTO> update(UUID id, EmailTemplateDTO templateDTO) {
        return emailTemplateRepository.findByIdAndDeletedAtIsNull(id).map(template -> {
            updateEntityFromDTO(template, templateDTO);
            template = emailTemplateRepository.save(template);
            return convertToDTO(template);
        });
    }
    
    public boolean delete(UUID id) {
        return emailTemplateRepository.findByIdAndDeletedAtIsNull(id).map(template -> {
            if (template.getIsSystem()) {
                throw new IllegalStateException("System templates cannot be deleted");
            }
            template.setDeletedAt(LocalDateTime.now());
            emailTemplateRepository.save(template);
            return true;
        }).orElse(false);
    }
    
    public TemplatePreviewDTO previewTemplate(UUID templateId, Map<String, String> variableValues) {
        return emailTemplateRepository.findByIdAndDeletedAtIsNull(templateId)
                .map(template -> {
                    TemplatePreviewDTO preview = new TemplatePreviewDTO();
                    preview.setSubject(replaceVariables(template.getSubject(), variableValues));
                    preview.setBody(replaceVariables(template.getBody(), variableValues));
                    preview.setVariables(extractVariables(template));
                    return preview;
                })
                .orElseThrow(() -> new IllegalArgumentException("Template not found"));
    }
    
    public EmailTemplateDTO applyTemplate(UUID templateId, Map<String, String> variableValues) {
        return emailTemplateRepository.findByIdAndDeletedAtIsNull(templateId)
                .map(template -> {
                    EmailTemplateDTO result = new EmailTemplateDTO();
                    result.setSubject(replaceVariables(template.getSubject(), variableValues));
                    result.setBody(replaceVariables(template.getBody(), variableValues));
                    return result;
                })
                .orElseThrow(() -> new IllegalArgumentException("Template not found"));
    }
    
    public List<String> extractVariables(EmailTemplate template) {
        Set<String> variables = new HashSet<>();
        
        if (template.getSubject() != null) {
            Matcher matcher = VARIABLE_PATTERN.matcher(template.getSubject());
            while (matcher.find()) {
                variables.add(matcher.group(1).trim());
            }
        }
        
        if (template.getBody() != null) {
            Matcher matcher = VARIABLE_PATTERN.matcher(template.getBody());
            while (matcher.find()) {
                variables.add(matcher.group(1).trim());
            }
        }
        
        return new ArrayList<>(variables);
    }
    
    private String replaceVariables(String text, Map<String, String> variableValues) {
        if (text == null) {
            return null;
        }
        
        String result = text;
        Matcher matcher = VARIABLE_PATTERN.matcher(text);
        
        while (matcher.find()) {
            String variableName = matcher.group(1).trim();
            String value = variableValues.getOrDefault(variableName, "{{" + variableName + "}}");
            result = result.replace("{{" + variableName + "}}", value);
        }
        
        return result;
    }
    
    private EmailTemplateDTO convertToDTO(EmailTemplate template) {
        EmailTemplateDTO dto = new EmailTemplateDTO();
        dto.setId(template.getId().toString());
        dto.setName(template.getName());
        dto.setSubject(template.getSubject());
        dto.setBody(template.getBody());
        dto.setCategory(template.getCategory());
        dto.setDescription(template.getDescription());
        dto.setIsActive(template.getIsActive());
        dto.setIsSystem(template.getIsSystem());
        dto.setLanguage(template.getLanguage());
        dto.setVariables(template.getVariables());
        dto.setRelatedModule(template.getRelatedModule());
        dto.setCreatedBy(template.getCreatedBy() != null ? template.getCreatedBy().toString() : null);
        dto.setUpdatedBy(template.getUpdatedBy() != null ? template.getUpdatedBy().toString() : null);
        dto.setCreatedAt(template.getCreatedAt());
        dto.setUpdatedAt(template.getUpdatedAt());
        return dto;
    }
    
    private EmailTemplate convertToEntity(EmailTemplateDTO dto) {
        EmailTemplate template = new EmailTemplate();
        updateEntityFromDTO(template, dto);
        return template;
    }
    
    private void updateEntityFromDTO(EmailTemplate template, EmailTemplateDTO dto) {
        if (dto.getName() != null) template.setName(dto.getName());
        if (dto.getSubject() != null) template.setSubject(dto.getSubject());
        if (dto.getBody() != null) template.setBody(dto.getBody());
        if (dto.getCategory() != null) template.setCategory(dto.getCategory());
        if (dto.getDescription() != null) template.setDescription(dto.getDescription());
        if (dto.getIsActive() != null) template.setIsActive(dto.getIsActive());
        if (dto.getIsSystem() != null) template.setIsSystem(dto.getIsSystem());
        if (dto.getLanguage() != null) template.setLanguage(dto.getLanguage());
        if (dto.getVariables() != null) template.setVariables(dto.getVariables());
        if (dto.getRelatedModule() != null) template.setRelatedModule(dto.getRelatedModule());
        if (dto.getCreatedBy() != null) template.setCreatedBy(UUID.fromString(dto.getCreatedBy()));
        if (dto.getUpdatedBy() != null) template.setUpdatedBy(UUID.fromString(dto.getUpdatedBy()));
    }
}

