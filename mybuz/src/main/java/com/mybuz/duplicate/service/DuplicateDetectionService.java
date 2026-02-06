package com.mybuz.duplicate.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.duplicate.dto.*;
import com.mybuz.duplicate.model.DuplicateRecord;
import com.mybuz.duplicate.model.DuplicateRule;
import com.mybuz.duplicate.repository.DuplicateRecordRepository;
import com.mybuz.duplicate.repository.DuplicateRuleRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class DuplicateDetectionService {
    
    @Autowired
    private DuplicateRuleRepository duplicateRuleRepository;
    
    @Autowired
    private DuplicateRecordRepository duplicateRecordRepository;
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private static final String GATEWAY_URL = "http://gateway-service:8080";
    
    // Duplicate Rule Management
    public List<DuplicateRuleDTO> getAllRules() {
        return duplicateRuleRepository.findAll().stream()
                .map(this::convertRuleToDTO)
                .collect(Collectors.toList());
    }
    
    public List<DuplicateRuleDTO> getRulesByModule(String moduleName) {
        return duplicateRuleRepository.findByModuleNameAndIsActiveTrue(moduleName).stream()
                .map(this::convertRuleToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<DuplicateRuleDTO> getRuleById(UUID id) {
        return duplicateRuleRepository.findById(id)
                .map(this::convertRuleToDTO);
    }
    
    public DuplicateRuleDTO createRule(DuplicateRuleDTO ruleDTO) {
        DuplicateRule rule = convertDTOToRule(ruleDTO);
        rule = duplicateRuleRepository.save(rule);
        return convertRuleToDTO(rule);
    }
    
    public Optional<DuplicateRuleDTO> updateRule(UUID id, DuplicateRuleDTO ruleDTO) {
        return duplicateRuleRepository.findById(id).map(rule -> {
            updateRuleFromDTO(rule, ruleDTO);
            rule = duplicateRuleRepository.save(rule);
            return convertRuleToDTO(rule);
        });
    }
    
    public boolean deleteRule(UUID id) {
        return duplicateRuleRepository.findById(id).map(rule -> {
            if (rule.getIsSystem()) {
                throw new IllegalStateException("System rules cannot be deleted");
            }
            duplicateRuleRepository.delete(rule);
            return true;
        }).orElse(false);
    }
    
    // Duplicate Detection
    public DuplicateCheckResponse checkDuplicates(DuplicateCheckRequest request) {
        List<DuplicateRule> rules = duplicateRuleRepository.findByModuleNameAndIsActiveTrue(request.getModuleName());
        List<DuplicateSuggestionDTO> suggestions = new ArrayList<>();
        
        for (DuplicateRule rule : rules) {
            List<DuplicateSuggestionDTO> ruleSuggestions = findDuplicates(request, rule);
            suggestions.addAll(ruleSuggestions);
        }
        
        // Remove duplicates and sort by similarity score
        suggestions = suggestions.stream()
                .collect(Collectors.toMap(
                    DuplicateSuggestionDTO::getRecordId,
                    s -> s,
                    (s1, s2) -> s1.getSimilarityScore() > s2.getSimilarityScore() ? s1 : s2
                ))
                .values()
                .stream()
                .sorted((s1, s2) -> Double.compare(s2.getSimilarityScore(), s1.getSimilarityScore()))
                .collect(Collectors.toList());
        
        DuplicateCheckResponse response = new DuplicateCheckResponse();
        response.setHasDuplicates(!suggestions.isEmpty());
        response.setSuggestions(suggestions);
        response.setTotalMatches(suggestions.size());
        
        return response;
    }
    
    private List<DuplicateSuggestionDTO> findDuplicates(DuplicateCheckRequest request, DuplicateRule rule) {
        List<DuplicateSuggestionDTO> suggestions = new ArrayList<>();
        
        try {
            // Get all records for the module
            List<Map<String, Object>> records = fetchRecordsFromModule(request.getModuleName());
            
            // Parse match fields
            List<String> matchFields = parseMatchFields(rule.getMatchFields());
            
            // Get record data
            Map<String, Object> recordData = request.getRecordData();
            
            for (Map<String, Object> record : records) {
                // Skip the same record if updating
                if (request.getRecordId() != null && 
                    record.get("id") != null && 
                    record.get("id").toString().equals(request.getRecordId())) {
                    continue;
                }
                
                double similarity = calculateSimilarity(recordData, record, matchFields, rule);
                
                if (similarity >= (rule.getSimilarityThreshold() != null ? rule.getSimilarityThreshold() : 0.8)) {
                    DuplicateSuggestionDTO suggestion = new DuplicateSuggestionDTO();
                    suggestion.setRecordId(record.get("id").toString());
                    suggestion.setRecord(record);
                    suggestion.setSimilarityScore(similarity);
                    suggestion.setMatchedFields(matchFields);
                    suggestion.setRuleId(rule.getId().toString());
                    suggestion.setRuleName(rule.getRuleName());
                    suggestions.add(suggestion);
                }
            }
        } catch (Exception e) {
            // Log error and continue
            e.printStackTrace();
        }
        
        return suggestions;
    }
    
    private double calculateSimilarity(Map<String, Object> record1, Map<String, Object> record2, 
                                       List<String> matchFields, DuplicateRule rule) {
        if ("Exact".equals(rule.getMatchType())) {
            return calculateExactMatch(record1, record2, matchFields);
        } else if ("Fuzzy".equals(rule.getMatchType()) || "Similarity".equals(rule.getMatchType())) {
            return calculateFuzzyMatch(record1, record2, matchFields);
        }
        return 0.0;
    }
    
    private double calculateExactMatch(Map<String, Object> record1, Map<String, Object> record2, 
                                      List<String> matchFields) {
        int matches = 0;
        for (String field : matchFields) {
            Object value1 = getNestedValue(record1, field);
            Object value2 = getNestedValue(record2, field);
            
            if (value1 != null && value2 != null) {
                String str1 = normalizeString(value1.toString());
                String str2 = normalizeString(value2.toString());
                if (str1.equals(str2)) {
                    matches++;
                }
            }
        }
        return matchFields.isEmpty() ? 0.0 : (double) matches / matchFields.size();
    }
    
    private double calculateFuzzyMatch(Map<String, Object> record1, Map<String, Object> record2, 
                                      List<String> matchFields) {
        double totalSimilarity = 0.0;
        int count = 0;
        
        for (String field : matchFields) {
            Object value1 = getNestedValue(record1, field);
            Object value2 = getNestedValue(record2, field);
            
            if (value1 != null && value2 != null) {
                String str1 = normalizeString(value1.toString());
                String str2 = normalizeString(value2.toString());
                double similarity = calculateStringSimilarity(str1, str2);
                totalSimilarity += similarity;
                count++;
            }
        }
        
        return count > 0 ? totalSimilarity / count : 0.0;
    }
    
    private double calculateStringSimilarity(String str1, String str2) {
        if (str1.equals(str2)) {
            return 1.0;
        }
        
        // Levenshtein distance-based similarity
        int maxLength = Math.max(str1.length(), str2.length());
        if (maxLength == 0) {
            return 1.0;
        }
        
        int distance = levenshteinDistance(str1, str2);
        return 1.0 - ((double) distance / maxLength);
    }
    
    private int levenshteinDistance(String s1, String s2) {
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];
        
        for (int i = 0; i <= s1.length(); i++) {
            for (int j = 0; j <= s2.length(); j++) {
                if (i == 0) {
                    dp[i][j] = j;
                } else if (j == 0) {
                    dp[i][j] = i;
                } else {
                    dp[i][j] = Math.min(
                        Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                        dp[i - 1][j - 1] + (s1.charAt(i - 1) == s2.charAt(j - 1) ? 0 : 1)
                    );
                }
            }
        }
        
        return dp[s1.length()][s2.length()];
    }
    
    private String normalizeString(String str) {
        return str.trim().toLowerCase().replaceAll("[^a-z0-9]", "");
    }
    
    private Object getNestedValue(Map<String, Object> map, String field) {
        String[] parts = field.split("\\.");
        Object value = map;
        for (String part : parts) {
            if (value instanceof Map) {
                value = ((Map<String, Object>) value).get(part);
            } else {
                return null;
            }
        }
        return value;
    }
    
    private List<String> parseMatchFields(String matchFieldsJson) {
        try {
            if (matchFieldsJson == null || matchFieldsJson.isEmpty()) {
                return Collections.emptyList();
            }
            return objectMapper.readValue(matchFieldsJson, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
    
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> fetchRecordsFromModule(String moduleName) {
        try {
            String endpoint = getModuleEndpoint(moduleName);
            if (endpoint == null) {
                return Collections.emptyList();
            }
            
            ResponseEntity<List> response = restTemplate.exchange(
                GATEWAY_URL + endpoint,
                HttpMethod.GET,
                new HttpEntity<>(new HttpHeaders()),
                List.class
            );
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Collections.emptyList();
    }
    
    private String getModuleEndpoint(String moduleName) {
        switch (moduleName.toLowerCase()) {
            case "account":
                return "/api/accounts";
            case "contact":
                return "/api/contacts";
            case "lead":
                return "/api/leads";
            case "opportunity":
                return "/api/opportunities";
            default:
                return null;
        }
    }
    
    // Duplicate Record Management
    public List<DuplicateRecordDTO> getAllDuplicateRecords(String moduleName, String status) {
        List<DuplicateRecord> records;
        if (moduleName != null && status != null) {
            records = duplicateRecordRepository.findByModuleNameAndStatus(moduleName, status);
        } else if (moduleName != null) {
            records = duplicateRecordRepository.findByModuleName(moduleName);
        } else if (status != null) {
            records = duplicateRecordRepository.findByStatus(status);
        } else {
            records = duplicateRecordRepository.findAll();
        }
        
        return records.stream()
                .map(this::convertRecordToDTO)
                .collect(Collectors.toList());
    }
    
    public DuplicateRecordDTO createDuplicateRecord(DuplicateRecordDTO recordDTO) {
        DuplicateRecord record = convertDTOToRecord(recordDTO);
        record = duplicateRecordRepository.save(record);
        return convertRecordToDTO(record);
    }
    
    public Optional<DuplicateRecordDTO> updateDuplicateRecordStatus(UUID id, String status, UUID resolvedBy) {
        return duplicateRecordRepository.findById(id).map(record -> {
            record.setStatus(status);
            record.setResolvedBy(resolvedBy);
            record.setResolvedAt(LocalDateTime.now());
            if ("Merged".equals(status)) {
                record.setMergedInto(record.getPrimaryRecordId());
            }
            record = duplicateRecordRepository.save(record);
            return convertRecordToDTO(record);
        });
    }
    
    // Conversion methods
    private DuplicateRuleDTO convertRuleToDTO(DuplicateRule rule) {
        DuplicateRuleDTO dto = new DuplicateRuleDTO();
        dto.setId(rule.getId().toString());
        dto.setModuleName(rule.getModuleName());
        dto.setRuleName(rule.getRuleName());
        dto.setDescription(rule.getDescription());
        dto.setMatchFields(rule.getMatchFields());
        dto.setMatchType(rule.getMatchType());
        dto.setSimilarityThreshold(rule.getSimilarityThreshold());
        dto.setIsActive(rule.getIsActive());
        dto.setIsSystem(rule.getIsSystem());
        dto.setCreatedBy(rule.getCreatedBy() != null ? rule.getCreatedBy().toString() : null);
        dto.setUpdatedBy(rule.getUpdatedBy() != null ? rule.getUpdatedBy().toString() : null);
        dto.setCreatedAt(rule.getCreatedAt());
        dto.setUpdatedAt(rule.getUpdatedAt());
        return dto;
    }
    
    private DuplicateRule convertDTOToRule(DuplicateRuleDTO dto) {
        DuplicateRule rule = new DuplicateRule();
        if (dto.getId() != null) {
            rule.setId(UUID.fromString(dto.getId()));
        }
        rule.setModuleName(dto.getModuleName());
        rule.setRuleName(dto.getRuleName());
        rule.setDescription(dto.getDescription());
        rule.setMatchFields(dto.getMatchFields());
        rule.setMatchType(dto.getMatchType());
        rule.setSimilarityThreshold(dto.getSimilarityThreshold());
        rule.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        rule.setIsSystem(dto.getIsSystem() != null ? dto.getIsSystem() : false);
        if (dto.getCreatedBy() != null) {
            rule.setCreatedBy(UUID.fromString(dto.getCreatedBy()));
        }
        if (dto.getUpdatedBy() != null) {
            rule.setUpdatedBy(UUID.fromString(dto.getUpdatedBy()));
        }
        return rule;
    }
    
    private void updateRuleFromDTO(DuplicateRule rule, DuplicateRuleDTO dto) {
        if (dto.getModuleName() != null) rule.setModuleName(dto.getModuleName());
        if (dto.getRuleName() != null) rule.setRuleName(dto.getRuleName());
        if (dto.getDescription() != null) rule.setDescription(dto.getDescription());
        if (dto.getMatchFields() != null) rule.setMatchFields(dto.getMatchFields());
        if (dto.getMatchType() != null) rule.setMatchType(dto.getMatchType());
        if (dto.getSimilarityThreshold() != null) rule.setSimilarityThreshold(dto.getSimilarityThreshold());
        if (dto.getIsActive() != null) rule.setIsActive(dto.getIsActive());
        if (dto.getUpdatedBy() != null) rule.setUpdatedBy(UUID.fromString(dto.getUpdatedBy()));
    }
    
    private DuplicateRecordDTO convertRecordToDTO(DuplicateRecord record) {
        DuplicateRecordDTO dto = new DuplicateRecordDTO();
        dto.setId(record.getId().toString());
        dto.setModuleName(record.getModuleName());
        dto.setPrimaryRecordId(record.getPrimaryRecordId().toString());
        dto.setDuplicateRecordId(record.getDuplicateRecordId().toString());
        dto.setRuleId(record.getRuleId() != null ? record.getRuleId().toString() : null);
        dto.setSimilarityScore(record.getSimilarityScore());
        dto.setMatchFields(record.getMatchFields());
        dto.setStatus(record.getStatus());
        dto.setMergedInto(record.getMergedInto() != null ? record.getMergedInto().toString() : null);
        dto.setDetectedBy(record.getDetectedBy() != null ? record.getDetectedBy().toString() : null);
        dto.setResolvedBy(record.getResolvedBy() != null ? record.getResolvedBy().toString() : null);
        dto.setDetectedAt(record.getDetectedAt());
        dto.setResolvedAt(record.getResolvedAt());
        dto.setCreatedAt(record.getCreatedAt());
        dto.setUpdatedAt(record.getUpdatedAt());
        return dto;
    }
    
    private DuplicateRecord convertDTOToRecord(DuplicateRecordDTO dto) {
        DuplicateRecord record = new DuplicateRecord();
        if (dto.getId() != null) {
            record.setId(UUID.fromString(dto.getId()));
        }
        record.setModuleName(dto.getModuleName());
        record.setPrimaryRecordId(UUID.fromString(dto.getPrimaryRecordId()));
        record.setDuplicateRecordId(UUID.fromString(dto.getDuplicateRecordId()));
        if (dto.getRuleId() != null) {
            record.setRuleId(UUID.fromString(dto.getRuleId()));
        }
        record.setSimilarityScore(dto.getSimilarityScore());
        record.setMatchFields(dto.getMatchFields());
        record.setStatus(dto.getStatus() != null ? dto.getStatus() : "Pending");
        if (dto.getMergedInto() != null) {
            record.setMergedInto(UUID.fromString(dto.getMergedInto()));
        }
        if (dto.getDetectedBy() != null) {
            record.setDetectedBy(UUID.fromString(dto.getDetectedBy()));
        }
        if (dto.getResolvedBy() != null) {
            record.setResolvedBy(UUID.fromString(dto.getResolvedBy()));
        }
        return record;
    }
}

