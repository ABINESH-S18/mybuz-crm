package com.mybuz.opportunity.controller;

import com.mybuz.opportunity.dto.KanbanBoardDTO;
import com.mybuz.opportunity.dto.OpportunityDTO;
import com.mybuz.opportunity.dto.OpportunityProductDTO;
import com.mybuz.opportunity.dto.UpdateStageDTO;
import com.mybuz.opportunity.service.OpportunityService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/opportunities")
//@CrossOrigin(origins = "*")
public class OpportunityController {
    
    @Autowired
    private OpportunityService opportunityService;
    
    @GetMapping
    public ResponseEntity<List<OpportunityDTO>> getAllOpportunities(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String salesStage) {
        
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(opportunityService.search(search));
        }
        
        if (salesStage != null && !salesStage.isEmpty()) {
            return ResponseEntity.ok(opportunityService.findBySalesStage(salesStage));
        }
        
        return ResponseEntity.ok(opportunityService.findAll());
    }
    
    @GetMapping("/pipeline")
    public ResponseEntity<List<OpportunityDTO>> getPipeline() {
        // Get opportunities for all pipeline stages
        List<String> stages = Arrays.asList(
            "Prospecting", "Qualification", "Needs Analysis", 
            "Value Proposition", "Id. Decision Makers", "Perception Analysis",
            "Proposal/Price Quote", "Negotiation/Review", "Closed Won", "Closed Lost"
        );
        return ResponseEntity.ok(opportunityService.findBySalesStages(stages));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<OpportunityDTO> getOpportunityById(@PathVariable UUID id) {
        return opportunityService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<OpportunityDTO>> getOpportunitiesByAccount(@PathVariable UUID accountId) {
        return ResponseEntity.ok(opportunityService.findByAccountId(accountId));
    }
    
    @GetMapping("/contact/{contactId}")
    public ResponseEntity<List<OpportunityDTO>> getOpportunitiesByContact(@PathVariable UUID contactId) {
        return ResponseEntity.ok(opportunityService.findByContactId(contactId));
    }
    
    @PostMapping
    public ResponseEntity<OpportunityDTO> createOpportunity(@Valid @RequestBody OpportunityDTO opportunityDTO) {
        OpportunityDTO created = opportunityService.create(opportunityDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<OpportunityDTO> updateOpportunity(@PathVariable UUID id, 
                                                             @Valid @RequestBody OpportunityDTO opportunityDTO) {
        return opportunityService.update(id, opportunityDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOpportunity(@PathVariable UUID id) {
        if (opportunityService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/kanban")
    public ResponseEntity<KanbanBoardDTO> getKanbanBoard() {
        return ResponseEntity.ok(opportunityService.getKanbanBoard());
    }
    
    @PatchMapping("/{id}/stage")
    public ResponseEntity<OpportunityDTO> updateStage(@PathVariable UUID id, 
                                                      @Valid @RequestBody UpdateStageDTO updateStageDTO) {
        return opportunityService.updateStage(id, updateStageDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    // Product Management Endpoints
    @GetMapping("/{id}/products")
    public ResponseEntity<List<OpportunityProductDTO>> getOpportunityProducts(@PathVariable UUID id) {
        return ResponseEntity.ok(opportunityService.getOpportunityProducts(id));
    }
    
    @PostMapping("/{id}/products")
    public ResponseEntity<OpportunityProductDTO> addProductToOpportunity(
            @PathVariable UUID id,
            @Valid @RequestBody OpportunityProductDTO productDTO) {
        OpportunityProductDTO created = opportunityService.addProductToOpportunity(id, productDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}/products/{productId}")
    public ResponseEntity<OpportunityProductDTO> updateOpportunityProduct(
            @PathVariable UUID id,
            @PathVariable UUID productId,
            @Valid @RequestBody OpportunityProductDTO productDTO) {
        return opportunityService.updateOpportunityProduct(id, productId, productDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}/products/{productId}")
    public ResponseEntity<Void> deleteOpportunityProduct(
            @PathVariable UUID id,
            @PathVariable UUID productId) {
        if (opportunityService.deleteOpportunityProduct(id, productId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

