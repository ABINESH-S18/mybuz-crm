package com.mybuz.territory.controller;

import com.mybuz.territory.dto.TerritoryAssignmentDTO;
import com.mybuz.territory.dto.TerritoryDTO;
import com.mybuz.territory.service.TerritoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/territories")
//@CrossOrigin(origins = "*")
public class TerritoryController {
    
    @Autowired
    private TerritoryService territoryService;
    
    @GetMapping
    public ResponseEntity<List<TerritoryDTO>> getAllTerritories(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String city) {
        
        if (userId != null) {
            return ResponseEntity.ok(territoryService.findByUser(userId));
        }
        
        if (type != null && !type.isEmpty()) {
            return ResponseEntity.ok(territoryService.findByType(type));
        }
        
        if (country != null) {
            return ResponseEntity.ok(territoryService.findByLocation(country, state, city));
        }
        
        if (status != null && !status.isEmpty()) {
            return ResponseEntity.ok(territoryService.findByStatus(status));
        }
        
        return ResponseEntity.ok(territoryService.findAll());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TerritoryDTO> getTerritoryById(@PathVariable UUID id) {
        return territoryService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/{id}/children")
    public ResponseEntity<List<TerritoryDTO>> getChildTerritories(@PathVariable UUID id) {
        return ResponseEntity.ok(territoryService.findChildren(id));
    }
    
    @PostMapping
    public ResponseEntity<TerritoryDTO> createTerritory(@Valid @RequestBody TerritoryDTO territoryDTO) {
        TerritoryDTO created = territoryService.create(territoryDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<TerritoryDTO> updateTerritory(@PathVariable UUID id, 
                                                       @Valid @RequestBody TerritoryDTO territoryDTO) {
        return territoryService.update(id, territoryDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTerritory(@PathVariable UUID id) {
        if (territoryService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/{id}/assignments")
    public ResponseEntity<List<TerritoryAssignmentDTO>> getTerritoryAssignments(@PathVariable UUID id) {
        return ResponseEntity.ok(territoryService.getTerritoryAssignments(id));
    }
    
    @PostMapping("/{id}/assignments")
    public ResponseEntity<TerritoryAssignmentDTO> assignUser(@PathVariable UUID id, 
                                                           @Valid @RequestBody TerritoryAssignmentDTO assignmentDTO) {
        TerritoryAssignmentDTO created = territoryService.assignUser(id, assignmentDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/assignments/{assignmentId}")
    public ResponseEntity<TerritoryAssignmentDTO> updateAssignment(@PathVariable UUID assignmentId, 
                                                                   @Valid @RequestBody TerritoryAssignmentDTO assignmentDTO) {
        return territoryService.updateAssignment(assignmentId, assignmentDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/assignments/{assignmentId}")
    public ResponseEntity<Void> removeAssignment(@PathVariable UUID assignmentId) {
        if (territoryService.removeAssignment(assignmentId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/users/{userId}/assignments")
    public ResponseEntity<List<TerritoryAssignmentDTO>> getUserAssignments(@PathVariable UUID userId) {
        return ResponseEntity.ok(territoryService.getUserAssignments(userId));
    }
}

