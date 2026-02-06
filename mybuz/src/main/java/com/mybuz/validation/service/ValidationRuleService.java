package com.mybuz.validation.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.validation.dto.ValidationRequest;
import com.mybuz.validation.dto.ValidationResult;
import com.mybuz.validation.dto.ValidationRuleDTO;
import com.mybuz.validation.model.ValidationRule;
import com.mybuz.validation.repository.ValidationRuleRepository;
import org.mvel2.MVEL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Transactional
public class ValidationRuleService {

    private static final Logger logger = LoggerFactory.getLogger(ValidationRuleService.class);

    @Autowired
    private ValidationRuleRepository ruleRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<ValidationRuleDTO> getRulesByEntityType(String entityType) {
        logger.info("Inside getRulesByEntityType for: '{}'", entityType);

        // Debug query - fetch everything for this entity to see if it's an
        // active/inactive issue
        List<ValidationRule> rules = ruleRepository.findByEntityType(entityType);
        logger.info("DB check: Found {} rules for entity '{}' (case-insensitive, all statuses)", rules.size(),
                entityType);

        if (rules.isEmpty()) {
            List<ValidationRule> totalAll = ruleRepository.findAll();
            logger.info("Global DB check: Total rules in table: {}", totalAll.size());
            if (!totalAll.isEmpty()) {
                logger.info("Sample rule entity type from DB: '{}'", totalAll.get(0).getEntityType());
            }
        }

        return rules.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public Optional<ValidationRuleDTO> getRuleById(UUID id) {
        return ruleRepository.findById(id)
                .map(this::toDTO);
    }

    public ValidationRuleDTO createRule(ValidationRuleDTO dto) {
        ValidationRule rule = toEntity(dto);
        rule = ruleRepository.save(rule);
        return toDTO(rule);
    }

    public Optional<ValidationRuleDTO> updateRule(UUID id, ValidationRuleDTO dto) {
        return ruleRepository.findById(id).map(existing -> {
            existing.setRuleName(dto.getRuleName());
            existing.setFieldName(dto.getFieldName());
            existing.setRuleType(dto.getRuleType());
            existing.setRuleExpression(dto.getRuleExpression());
            existing.setErrorMessage(dto.getErrorMessage());
            existing.setValidationTrigger(dto.getValidationTrigger());
            existing.setPriority(dto.getPriority());
            existing.setIsActive(dto.getIsActive());
            existing.setIsBlocking(dto.getIsBlocking());
            existing.setDescription(dto.getDescription());
            existing.setRelatedFields(dto.getRelatedFields());

            existing = ruleRepository.save(existing);
            return toDTO(existing);
        });
    }

    public void deleteRule(UUID id) {
        ruleRepository.deleteById(id);
    }

    public ValidationResult validate(ValidationRequest request) {
        ValidationResult result = new ValidationResult();

        // Get applicable rules
        List<ValidationRule> rules = getApplicableRules(
                request.getEntityType(),
                request.getOperation());

        // Evaluate each rule
        for (ValidationRule rule : rules) {
            try {
                boolean isValid = evaluateRule(rule, request.getFieldValues());

                if (!isValid) {
                    String message = rule.getErrorMessage() != null
                            ? rule.getErrorMessage()
                            : "Validation failed for " + (rule.getFieldName() != null ? rule.getFieldName() : "fields");

                    if (rule.getIsBlocking()) {
                        result.addError(rule.getFieldName(), message);
                    } else {
                        result.addWarning(rule.getFieldName(), message);
                    }
                }
            } catch (Exception e) {
                // Log error and continue with other rules
                result.addError(rule.getFieldName(), "Validation rule error: " + e.getMessage());
            }
        }

        return result;
    }

    private List<ValidationRule> getApplicableRules(String entityType, String operation) {
        ValidationRule.ValidationTrigger trigger;

        if ("CREATE".equals(operation)) {
            trigger = ValidationRule.ValidationTrigger.ON_CREATE;
        } else if ("UPDATE".equals(operation)) {
            trigger = ValidationRule.ValidationTrigger.ON_UPDATE;
        } else {
            trigger = ValidationRule.ValidationTrigger.ON_SAVE;
        }

        return ruleRepository.findByEntityTypeAndValidationTriggerAndIsActiveTrueOrderByPriorityDesc(
                entityType, trigger);
    }

    private boolean evaluateRule(ValidationRule rule, Map<String, Object> fieldValues) {
        switch (rule.getRuleType()) {
            case REQUIRED:
                return evaluateRequired(rule, fieldValues);
            case UNIQUE:
                // Unique validation requires database check - handled separately
                return true;
            case MIN_LENGTH:
                return evaluateMinLength(rule, fieldValues);
            case MAX_LENGTH:
                return evaluateMaxLength(rule, fieldValues);
            case MIN_VALUE:
                return evaluateMinValue(rule, fieldValues);
            case MAX_VALUE:
                return evaluateMaxValue(rule, fieldValues);
            case PATTERN:
                return evaluatePattern(rule, fieldValues);
            case CUSTOM_EXPRESSION:
                return evaluateCustomExpression(rule, fieldValues);
            case CROSS_FIELD:
                return evaluateCrossField(rule, fieldValues);
            default:
                return true;
        }
    }

    private boolean evaluateRequired(ValidationRule rule, Map<String, Object> fieldValues) {
        if (rule.getFieldName() == null)
            return true;
        Object value = fieldValues.get(rule.getFieldName());
        return value != null && !value.toString().trim().isEmpty();
    }

    private boolean evaluateMinLength(ValidationRule rule, Map<String, Object> fieldValues) {
        if (rule.getFieldName() == null)
            return true;
        Object value = fieldValues.get(rule.getFieldName());
        if (value == null)
            return true;
        try {
            int minLength = Integer.parseInt(rule.getRuleExpression());
            return value.toString().length() >= minLength;
        } catch (NumberFormatException e) {
            return true;
        }
    }

    private boolean evaluateMaxLength(ValidationRule rule, Map<String, Object> fieldValues) {
        if (rule.getFieldName() == null)
            return true;
        Object value = fieldValues.get(rule.getFieldName());
        if (value == null)
            return true;
        try {
            int maxLength = Integer.parseInt(rule.getRuleExpression());
            return value.toString().length() <= maxLength;
        } catch (NumberFormatException e) {
            return true;
        }
    }

    private boolean evaluateMinValue(ValidationRule rule, Map<String, Object> fieldValues) {
        if (rule.getFieldName() == null)
            return true;
        Object value = fieldValues.get(rule.getFieldName());
        if (value == null)
            return true;
        try {
            double minValue = Double.parseDouble(rule.getRuleExpression());
            double numValue = Double.parseDouble(value.toString());
            return numValue >= minValue;
        } catch (NumberFormatException e) {
            return true;
        }
    }

    private boolean evaluateMaxValue(ValidationRule rule, Map<String, Object> fieldValues) {
        if (rule.getFieldName() == null)
            return true;
        Object value = fieldValues.get(rule.getFieldName());
        if (value == null)
            return true;
        try {
            double maxValue = Double.parseDouble(rule.getRuleExpression());
            double numValue = Double.parseDouble(value.toString());
            return numValue <= maxValue;
        } catch (NumberFormatException e) {
            return true;
        }
    }

    private boolean evaluatePattern(ValidationRule rule, Map<String, Object> fieldValues) {
        if (rule.getFieldName() == null)
            return true;
        Object value = fieldValues.get(rule.getFieldName());
        if (value == null)
            return true;
        try {
            Pattern pattern = Pattern.compile(rule.getRuleExpression());
            return pattern.matcher(value.toString()).matches();
        } catch (Exception e) {
            return true;
        }
    }

    private boolean evaluateCustomExpression(ValidationRule rule, Map<String, Object> fieldValues) {
        try {
            Serializable compiled = MVEL.compileExpression(rule.getRuleExpression());
            Object result = MVEL.executeExpression(compiled, fieldValues);
            return result instanceof Boolean ? (Boolean) result : true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean evaluateCrossField(ValidationRule rule, Map<String, Object> fieldValues) {
        try {
            List<String> relatedFields = rule.getRelatedFields() != null
                    ? objectMapper.readValue(rule.getRelatedFields(), new TypeReference<List<String>>() {
                    })
                    : new ArrayList<>();

            Serializable compiled = MVEL.compileExpression(rule.getRuleExpression());
            Object result = MVEL.executeExpression(compiled, fieldValues);
            return result instanceof Boolean ? (Boolean) result : true;
        } catch (Exception e) {
            return false;
        }
    }

    private ValidationRuleDTO toDTO(ValidationRule rule) {
        ValidationRuleDTO dto = new ValidationRuleDTO();
        dto.setId(rule.getId());
        dto.setRuleName(rule.getRuleName());
        dto.setEntityType(rule.getEntityType());
        dto.setFieldName(rule.getFieldName());
        dto.setRuleType(rule.getRuleType());
        dto.setRuleExpression(rule.getRuleExpression());
        dto.setErrorMessage(rule.getErrorMessage());
        dto.setValidationTrigger(rule.getValidationTrigger());
        dto.setPriority(rule.getPriority());
        dto.setIsActive(rule.getIsActive());
        dto.setIsBlocking(rule.getIsBlocking());
        dto.setDescription(rule.getDescription());
        dto.setRelatedFields(rule.getRelatedFields());
        dto.setCreatedBy(rule.getCreatedBy());
        dto.setCreatedAt(rule.getCreatedAt());
        dto.setUpdatedAt(rule.getUpdatedAt());
        return dto;
    }

    private ValidationRule toEntity(ValidationRuleDTO dto) {
        ValidationRule rule = new ValidationRule();
        rule.setRuleName(dto.getRuleName());
        rule.setEntityType(dto.getEntityType());
        rule.setFieldName(dto.getFieldName());
        rule.setRuleType(dto.getRuleType());
        rule.setRuleExpression(dto.getRuleExpression());
        rule.setErrorMessage(dto.getErrorMessage());
        rule.setValidationTrigger(dto.getValidationTrigger());
        rule.setPriority(dto.getPriority());
        rule.setIsActive(dto.getIsActive());
        rule.setIsBlocking(dto.getIsBlocking());
        rule.setDescription(dto.getDescription());
        rule.setRelatedFields(dto.getRelatedFields());
        rule.setCreatedBy(dto.getCreatedBy());
        return rule;
    }
}
