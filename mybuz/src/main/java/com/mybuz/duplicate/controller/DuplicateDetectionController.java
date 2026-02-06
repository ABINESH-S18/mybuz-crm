package com.mybuz.duplicate.controller;

import com.mybuz.duplicate.dto.*;
import com.mybuz.duplicate.service.DuplicateDetectionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/duplicates")
//@CrossOrigin(origins = "*")
public class DuplicateDetectionController {
    
    @Autowired
    private DuplicateDetectionService duplicateDetectionService;
    
    // Duplicate Check
    @PostMapping("/check")
    public ResponseEntity<DuplicateCheckResponse> checkDuplicates(@Valid @RequestBody DuplicateCheckRequest request) {
        DuplicateCheckResponse response = duplicateDetectionService.checkDuplicates(request);
        return ResponseEntity.ok(response);
    }
    
    // Duplicate Rules
    @GetMapping("/rules")
    public ResponseEntity<List<DuplicateRuleDTO>> getAllRules(
            @RequestParam(required = false) String moduleName) {
        if (moduleName != null && !moduleName.isEmpty()) {
            return ResponseEntity.ok(duplicateDetectionService.getRulesByModule(moduleName));
        }
        return ResponseEntity.ok(duplicateDetectionService.getAllRules());
    }
    
    @GetMapping("/rules/{id}")
    public ResponseEntity<DuplicateRuleDTO> getRuleById(@PathVariable UUID id) {
        return duplicateDetectionService.getRuleById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/rules")
    public ResponseEntity<DuplicateRuleDTO> createRule(@Valid @RequestBody DuplicateRuleDTO ruleDTO) {
        DuplicateRuleDTO created = duplicateDetectionService.createRule(ruleDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/rules/{id}")
    public ResponseEntity<DuplicateRuleDTO> updateRule(@PathVariable UUID id,
                                                      @Valid @RequestBody DuplicateRuleDTO ruleDTO) {
        return duplicateDetectionService.updateRule(id, ruleDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/rules/{id}")
    public ResponseEntity<Void> deleteRule(@PathVariable UUID id) {
        try {
            if (duplicateDetectionService.deleteRule(id)) {
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    // Duplicate Records
    @GetMapping("/records")
    public ResponseEntity<List<DuplicateRecordDTO>> getAllDuplicateRecords(
            @RequestParam(required = false) String moduleName,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(duplicateDetectionService.getAllDuplicateRecords(moduleName, status));
    }
    
    @PostMapping("/records")
    public ResponseEntity<DuplicateRecordDTO> createDuplicateRecord(@Valid @RequestBody DuplicateRecordDTO recordDTO) {
        DuplicateRecordDTO created = duplicateDetectionService.createDuplicateRecord(recordDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/records/{id}/status")
    public ResponseEntity<DuplicateRecordDTO> updateDuplicateRecordStatus(
            @PathVariable UUID id,
            @RequestParam String status,
            @RequestParam(required = false) UUID resolvedBy) {
        return duplicateDetectionService.updateDuplicateRecordStatus(id, status, resolvedBy)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}

