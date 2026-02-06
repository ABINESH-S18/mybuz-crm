package com.mybuz.lead.controller;

import com.mybuz.lead.dto.LeadConversionRequest;
import com.mybuz.lead.dto.LeadDTO;
import com.mybuz.lead.dto.LeadProductInterestDTO;
import com.mybuz.lead.service.LeadService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/leads")
//@CrossOrigin(origins = "*")
public class LeadController {
    
    @Autowired
    private LeadService leadService;
    
    @GetMapping
    public ResponseEntity<List<LeadDTO>> getAllLeads(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String leadSource,
            @RequestParam(required = false) Boolean converted) {
        
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(leadService.search(search));
        }
        
        if (status != null && !status.isEmpty()) {
            return ResponseEntity.ok(leadService.findByStatus(status));
        }
        
        if (leadSource != null && !leadSource.isEmpty()) {
            return ResponseEntity.ok(leadService.findByLeadSource(leadSource));
        }
        
        if (converted != null) {
            return ResponseEntity.ok(leadService.findByConverted(converted));
        }
        
        return ResponseEntity.ok(leadService.findAll());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<LeadDTO> getLeadById(@PathVariable UUID id) {
        return leadService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<LeadDTO> createLead(@Valid @RequestBody LeadDTO leadDTO) {
        LeadDTO created = leadService.create(leadDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<LeadDTO> updateLead(@PathVariable UUID id, 
                                             @Valid @RequestBody LeadDTO leadDTO) {
        return leadService.update(id, leadDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLead(@PathVariable UUID id) {
        if (leadService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping("/{id}/convert")
    public ResponseEntity<LeadDTO> convertLead(@PathVariable UUID id,
                                               @Valid @RequestBody LeadConversionRequest conversionRequest) {
        try {
            LeadDTO converted = leadService.convertLead(id, conversionRequest);
            return ResponseEntity.ok(converted);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // Product Interest Management Endpoints
    @GetMapping("/{id}/product-interests")
    public ResponseEntity<List<LeadProductInterestDTO>> getLeadProductInterests(@PathVariable UUID id) {
        return ResponseEntity.ok(leadService.getLeadProductInterests(id));
    }
    
    @PostMapping("/{id}/product-interests")
    public ResponseEntity<LeadProductInterestDTO> addProductInterestToLead(
            @PathVariable UUID id,
            @Valid @RequestBody LeadProductInterestDTO interestDTO) {
        LeadProductInterestDTO created = leadService.addProductInterestToLead(id, interestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}/product-interests/{interestId}")
    public ResponseEntity<LeadProductInterestDTO> updateLeadProductInterest(
            @PathVariable UUID id,
            @PathVariable UUID interestId,
            @Valid @RequestBody LeadProductInterestDTO interestDTO) {
        return leadService.updateLeadProductInterest(id, interestId, interestDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}/product-interests/{interestId}")
    public ResponseEntity<Void> deleteLeadProductInterest(
            @PathVariable UUID id,
            @PathVariable UUID interestId) {
        if (leadService.deleteLeadProductInterest(id, interestId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

