package com.mybuz.relationships.repository;

import com.mybuz.relationships.model.Relationship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RelationshipRepository extends JpaRepository<Relationship, UUID> {
    
    List<Relationship> findBySourceEntityTypeAndSourceEntityId(String sourceEntityType, String sourceEntityId);
    
    List<Relationship> findByTargetEntityTypeAndTargetEntityId(String targetEntityType, String targetEntityId);
    
    @Query("SELECT r FROM Relationship r WHERE (r.sourceEntityType = :entityType AND r.sourceEntityId = :entityId) OR (r.targetEntityType = :entityType AND r.targetEntityId = :entityId)")
    List<Relationship> findByEntity(@Param("entityType") String entityType, @Param("entityId") String entityId);
    
    List<Relationship> findBySourceEntityTypeAndSourceEntityIdAndRelationshipType(
        String sourceEntityType, String sourceEntityId, String relationshipType);
    
    List<Relationship> findByTargetEntityTypeAndTargetEntityIdAndRelationshipType(
        String targetEntityType, String targetEntityId, String relationshipType);
    
    @Query("SELECT COUNT(r) FROM Relationship r WHERE (r.sourceEntityType = :entityType AND r.sourceEntityId = :entityId) OR (r.targetEntityType = :entityType AND r.targetEntityId = :entityId)")
    Long countByEntity(@Param("entityType") String entityType, @Param("entityId") String entityId);
}

