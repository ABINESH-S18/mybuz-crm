package com.mybuz.relationships.controller;

import com.mybuz.relationships.dto.RelationshipDTO;
import com.mybuz.relationships.service.RelationshipService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/relationships")
//@CrossOrigin(origins = "*")
public class RelationshipController {
    
    @Autowired
    private RelationshipService relationshipService;
    
    @GetMapping("/entity/{entityType}/{entityId}")
    public ResponseEntity<List<RelationshipDTO>> getRelationshipsByEntity(
            @PathVariable String entityType,
            @PathVariable String entityId) {
        return ResponseEntity.ok(relationshipService.getRelationshipsByEntity(entityType, entityId));
    }
    
    @GetMapping("/entity/{entityType}/{entityId}/outgoing")
    public ResponseEntity<List<RelationshipDTO>> getOutgoingRelationships(
            @PathVariable String entityType,
            @PathVariable String entityId) {
        return ResponseEntity.ok(relationshipService.getOutgoingRelationships(entityType, entityId));
    }
    
    @GetMapping("/entity/{entityType}/{entityId}/incoming")
    public ResponseEntity<List<RelationshipDTO>> getIncomingRelationships(
            @PathVariable String entityType,
            @PathVariable String entityId) {
        return ResponseEntity.ok(relationshipService.getIncomingRelationships(entityType, entityId));
    }
    
    @GetMapping("/entity/{entityType}/{entityId}/type/{relationshipType}")
    public ResponseEntity<List<RelationshipDTO>> getRelationshipsByType(
            @PathVariable String entityType,
            @PathVariable String entityId,
            @PathVariable String relationshipType) {
        return ResponseEntity.ok(relationshipService.getRelationshipsByType(entityType, entityId, relationshipType));
    }
    
    @GetMapping("/entity/{entityType}/{entityId}/count")
    public ResponseEntity<Long> getRelationshipCount(
            @PathVariable String entityType,
            @PathVariable String entityId) {
        return ResponseEntity.ok(relationshipService.getRelationshipCount(entityType, entityId));
    }
    
    @PostMapping
    public ResponseEntity<RelationshipDTO> createRelationship(@Valid @RequestBody RelationshipDTO dto) {
        RelationshipDTO created = relationshipService.createRelationship(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<RelationshipDTO> updateRelationship(
            @PathVariable UUID id,
            @Valid @RequestBody RelationshipDTO dto) {
        RelationshipDTO updated = relationshipService.updateRelationship(id, dto);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRelationship(@PathVariable UUID id) {
        relationshipService.deleteRelationship(id);
        return ResponseEntity.noContent().build();
    }
}

