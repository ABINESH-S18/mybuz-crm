package com.mybuz.validation.controller;

import com.mybuz.validation.dto.ValidationRequest;
import com.mybuz.validation.dto.ValidationResult;
import com.mybuz.validation.dto.ValidationRuleDTO;
import com.mybuz.validation.service.ValidationRuleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/validation-rules")
// @CrossOrigin(origins = "*")
public class ValidationRuleController {

    private static final Logger logger = LoggerFactory.getLogger(ValidationRuleController.class);

    @Autowired
    private ValidationRuleService ruleService;

    @GetMapping("/entity/{entityType}")
    public ResponseEntity<?> getRulesByEntityType(@PathVariable String entityType) {
        logger.info("Fetching validation rules for entity type: '{}'", entityType);
        try {
            List<ValidationRuleDTO> rules = ruleService.getRulesByEntityType(entityType);
            logger.info("Found {} rules for entity type: '{}'", rules.size(), entityType);
            return ResponseEntity.ok(rules);
        } catch (Exception e) {
            logger.error("Error fetching rules for entity type: '{}'", entityType, e);
            // Ippadi mathuna browser-laye error message-ah pakkalam
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ValidationRuleDTO> getRuleById(@PathVariable UUID id) {
        return ruleService.getRuleById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ValidationRuleDTO> createRule(@Valid @RequestBody ValidationRuleDTO dto) {
        ValidationRuleDTO created = ruleService.createRule(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ValidationRuleDTO> updateRule(@PathVariable UUID id,
            @Valid @RequestBody ValidationRuleDTO dto) {
        return ruleService.updateRule(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRule(@PathVariable UUID id) {
        ruleService.deleteRule(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/validate")
    public ResponseEntity<ValidationResult> validate(@Valid @RequestBody ValidationRequest request) {
        ValidationResult result = ruleService.validate(request);
        return ResponseEntity.ok(result);
    }
}
