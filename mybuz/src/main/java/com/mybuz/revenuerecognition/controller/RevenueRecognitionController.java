package com.mybuz.revenuerecognition.controller;

import com.mybuz.revenuerecognition.dto.RevenueRecognitionRuleDTO;
import com.mybuz.revenuerecognition.dto.RevenueRecognitionScheduleDTO;
import com.mybuz.revenuerecognition.dto.RevenueSummaryDTO;
import com.mybuz.revenuerecognition.service.RevenueRecognitionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/revenue-recognition")
//@CrossOrigin(origins = "*")
public class RevenueRecognitionController {
    
    @Autowired
    private RevenueRecognitionService recognitionService;
    
    @GetMapping("/rules")
    public ResponseEntity<List<RevenueRecognitionRuleDTO>> getAllRules() {
        return ResponseEntity.ok(recognitionService.findAllRules());
    }
    
    @GetMapping("/rules/{id}")
    public ResponseEntity<RevenueRecognitionRuleDTO> getRuleById(@PathVariable UUID id) {
        return recognitionService.findRuleById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/rules")
    public ResponseEntity<RevenueRecognitionRuleDTO> createRule(@Valid @RequestBody RevenueRecognitionRuleDTO dto) {
        RevenueRecognitionRuleDTO created = recognitionService.createRule(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/rules/{id}")
    public ResponseEntity<RevenueRecognitionRuleDTO> updateRule(@PathVariable UUID id, 
                                                                @Valid @RequestBody RevenueRecognitionRuleDTO dto) {
        return recognitionService.updateRule(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/schedules/create")
    public ResponseEntity<List<RevenueRecognitionScheduleDTO>> createSchedule(
            @RequestParam UUID entityId,
            @RequestParam String entityType,
            @RequestParam BigDecimal totalAmount,
            @RequestParam(required = false) String productCategory) {
        try {
            List<RevenueRecognitionScheduleDTO> schedules = recognitionService.createRecognitionSchedule(
                    entityId, entityType, totalAmount, productCategory);
            return ResponseEntity.status(HttpStatus.CREATED).body(schedules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/schedules/entity/{entityId}")
    public ResponseEntity<List<RevenueRecognitionScheduleDTO>> getSchedulesForEntity(
            @PathVariable UUID entityId,
            @RequestParam String entityType) {
        return ResponseEntity.ok(recognitionService.getSchedulesForEntity(entityId, entityType));
    }
    
    @PostMapping("/schedules/{scheduleId}/recognize")
    public ResponseEntity<RevenueRecognitionScheduleDTO> recognizeRevenue(@PathVariable UUID scheduleId) {
        return recognitionService.recognizeRevenue(scheduleId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/summary")
    public ResponseEntity<RevenueSummaryDTO> getRevenueSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID accountId) {
        RevenueSummaryDTO summary = recognitionService.getRevenueSummary(startDate, endDate, accountId);
        return ResponseEntity.ok(summary);
    }
    
    @GetMapping("/account/{accountId}/recognized")
    public ResponseEntity<BigDecimal> getTotalRecognizedRevenue(@PathVariable UUID accountId) {
        BigDecimal total = recognitionService.getTotalRecognizedRevenue(accountId);
        return ResponseEntity.ok(total);
    }
    
    @GetMapping("/account/{accountId}/deferred")
    public ResponseEntity<BigDecimal> getTotalDeferredRevenue(@PathVariable UUID accountId) {
        BigDecimal total = recognitionService.getTotalDeferredRevenue(accountId);
        return ResponseEntity.ok(total);
    }
}

