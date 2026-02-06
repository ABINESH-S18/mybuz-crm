package com.mybuz.sla.controller;

import com.mybuz.sla.dto.SlaDefinitionDTO;
import com.mybuz.sla.dto.SlaTrackingDTO;
import com.mybuz.sla.service.SlaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sla")
//@CrossOrigin(origins = "*")
public class SlaController {
    
    @Autowired
    private SlaService slaService;
    
    @GetMapping("/definitions")
    public ResponseEntity<List<SlaDefinitionDTO>> getAllSlaDefinitions() {
        return ResponseEntity.ok(slaService.findAllSlaDefinitions());
    }
    
    @GetMapping("/definitions/{id}")
    public ResponseEntity<SlaDefinitionDTO> getSlaDefinitionById(@PathVariable UUID id) {
        return slaService.findSlaDefinitionById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/definitions")
    public ResponseEntity<SlaDefinitionDTO> createSlaDefinition(@Valid @RequestBody SlaDefinitionDTO dto) {
        SlaDefinitionDTO created = slaService.createSlaDefinition(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/definitions/{id}")
    public ResponseEntity<SlaDefinitionDTO> updateSlaDefinition(@PathVariable UUID id, 
                                                                @Valid @RequestBody SlaDefinitionDTO dto) {
        return slaService.updateSlaDefinition(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/tracking/initialize")
    public ResponseEntity<SlaTrackingDTO> initializeTracking(
            @RequestParam UUID entityId,
            @RequestParam String entityType,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String caseType) {
        try {
            SlaTrackingDTO tracking = slaService.initializeSlaTracking(entityId, entityType, priority, caseType);
            return ResponseEntity.status(HttpStatus.CREATED).body(tracking);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/tracking/{entityId}")
    public ResponseEntity<SlaTrackingDTO> getTracking(
            @PathVariable UUID entityId,
            @RequestParam String entityType) {
        return slaService.getSlaTracking(entityId, entityType)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/tracking/{entityId}/first-response")
    public ResponseEntity<Void> updateFirstResponse(
            @PathVariable UUID entityId,
            @RequestParam String entityType,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime responseTime) {
        slaService.updateFirstResponse(entityId, entityType, responseTime);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/tracking/{entityId}/resolution")
    public ResponseEntity<Void> updateResolution(
            @PathVariable UUID entityId,
            @RequestParam String entityType,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime resolutionTime) {
        slaService.updateResolution(entityId, entityType, resolutionTime);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/tracking/breached")
    public ResponseEntity<List<SlaTrackingDTO>> getBreachedSlas(
            @RequestParam String entityType) {
        return ResponseEntity.ok(slaService.findBreachedSlas(entityType));
    }
    
    @GetMapping("/tracking/overdue/first-response")
    public ResponseEntity<List<SlaTrackingDTO>> getOverdueFirstResponse(
            @RequestParam String entityType) {
        return ResponseEntity.ok(slaService.findOverdueFirstResponse(entityType));
    }
    
    @GetMapping("/tracking/overdue/resolution")
    public ResponseEntity<List<SlaTrackingDTO>> getOverdueResolution(
            @RequestParam String entityType) {
        return ResponseEntity.ok(slaService.findOverdueResolution(entityType));
    }
}

