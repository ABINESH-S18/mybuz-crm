package com.mybuz.relationships.service;

import com.mybuz.relationships.dto.RelationshipDTO;
import com.mybuz.relationships.model.Relationship;
import com.mybuz.relationships.repository.RelationshipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class RelationshipService {
    
    @Autowired
    private RelationshipRepository relationshipRepository;
    
    public List<RelationshipDTO> getRelationshipsByEntity(String entityType, String entityId) {
        return relationshipRepository.findByEntity(entityType, entityId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<RelationshipDTO> getOutgoingRelationships(String entityType, String entityId) {
        return relationshipRepository.findBySourceEntityTypeAndSourceEntityId(entityType, entityId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<RelationshipDTO> getIncomingRelationships(String entityType, String entityId) {
        return relationshipRepository.findByTargetEntityTypeAndTargetEntityId(entityType, entityId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<RelationshipDTO> getRelationshipsByType(String entityType, String entityId, String relationshipType) {
        List<Relationship> outgoing = relationshipRepository.findBySourceEntityTypeAndSourceEntityIdAndRelationshipType(
            entityType, entityId, relationshipType);
        List<Relationship> incoming = relationshipRepository.findByTargetEntityTypeAndTargetEntityIdAndRelationshipType(
            entityType, entityId, relationshipType);
        
        return java.util.stream.Stream.concat(outgoing.stream(), incoming.stream())
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public RelationshipDTO createRelationship(RelationshipDTO dto) {
        Relationship relationship = toEntity(dto);
        relationship = relationshipRepository.save(relationship);
        
        // Create reverse relationship if bidirectional
        if (relationship.getIsBidirectional() != null && relationship.getIsBidirectional()) {
            Relationship reverse = new Relationship();
            reverse.setSourceEntityType(relationship.getTargetEntityType());
            reverse.setSourceEntityId(relationship.getTargetEntityId());
            reverse.setSourceEntityName(relationship.getTargetEntityName());
            reverse.setTargetEntityType(relationship.getSourceEntityType());
            reverse.setTargetEntityId(relationship.getSourceEntityId());
            reverse.setTargetEntityName(relationship.getSourceEntityName());
            reverse.setRelationshipType(getReverseRelationshipType(relationship.getRelationshipType()));
            reverse.setDescription(relationship.getDescription());
            reverse.setStrength(relationship.getStrength());
            reverse.setIsActive(relationship.getIsActive());
            reverse.setIsBidirectional(false); // Prevent infinite loop
            reverse.setStartDate(relationship.getStartDate());
            reverse.setEndDate(relationship.getEndDate());
            reverse.setCreatedBy(relationship.getCreatedBy());
            relationshipRepository.save(reverse);
        }
        
        return toDTO(relationship);
    }
    
    public RelationshipDTO updateRelationship(UUID id, RelationshipDTO dto) {
        return relationshipRepository.findById(id).map(existing -> {
            existing.setRelationshipType(dto.getRelationshipType());
            existing.setDescription(dto.getDescription());
            existing.setStrength(dto.getStrength());
            existing.setIsActive(dto.getIsActive());
            existing.setStartDate(dto.getStartDate());
            existing.setEndDate(dto.getEndDate());
            
            existing = relationshipRepository.save(existing);
            return toDTO(existing);
        }).orElse(null);
    }
    
    public void deleteRelationship(UUID id) {
        relationshipRepository.deleteById(id);
    }
    
    public Long getRelationshipCount(String entityType, String entityId) {
        return relationshipRepository.countByEntity(entityType, entityId);
    }
    
    private String getReverseRelationshipType(String relationshipType) {
        // Map relationship types to their reverse
        switch (relationshipType.toLowerCase()) {
            case "parent": return "child";
            case "child": return "parent";
            case "manager": return "reports_to";
            case "reports_to": return "manager";
            default: return relationshipType; // Default to same type
        }
    }
    
    private RelationshipDTO toDTO(Relationship relationship) {
        RelationshipDTO dto = new RelationshipDTO();
        dto.setId(relationship.getId());
        dto.setSourceEntityType(relationship.getSourceEntityType());
        dto.setSourceEntityId(relationship.getSourceEntityId());
        dto.setSourceEntityName(relationship.getSourceEntityName());
        dto.setTargetEntityType(relationship.getTargetEntityType());
        dto.setTargetEntityId(relationship.getTargetEntityId());
        dto.setTargetEntityName(relationship.getTargetEntityName());
        dto.setRelationshipType(relationship.getRelationshipType());
        dto.setDescription(relationship.getDescription());
        dto.setStrength(relationship.getStrength());
        dto.setIsActive(relationship.getIsActive());
        dto.setIsBidirectional(relationship.getIsBidirectional());
        dto.setStartDate(relationship.getStartDate());
        dto.setEndDate(relationship.getEndDate());
        dto.setCreatedBy(relationship.getCreatedBy());
        dto.setCreatedAt(relationship.getCreatedAt());
        dto.setUpdatedAt(relationship.getUpdatedAt());
        return dto;
    }
    
    private Relationship toEntity(RelationshipDTO dto) {
        Relationship relationship = new Relationship();
        relationship.setSourceEntityType(dto.getSourceEntityType());
        relationship.setSourceEntityId(dto.getSourceEntityId());
        relationship.setSourceEntityName(dto.getSourceEntityName());
        relationship.setTargetEntityType(dto.getTargetEntityType());
        relationship.setTargetEntityId(dto.getTargetEntityId());
        relationship.setTargetEntityName(dto.getTargetEntityName());
        relationship.setRelationshipType(dto.getRelationshipType());
        relationship.setDescription(dto.getDescription());
        relationship.setStrength(dto.getStrength() != null ? dto.getStrength() : Relationship.RelationshipStrength.MEDIUM);
        relationship.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        relationship.setIsBidirectional(dto.getIsBidirectional() != null ? dto.getIsBidirectional() : false);
        relationship.setStartDate(dto.getStartDate());
        relationship.setEndDate(dto.getEndDate());
        relationship.setCreatedBy(dto.getCreatedBy());
        return relationship;
    }
}

