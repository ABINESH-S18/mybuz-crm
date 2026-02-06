package com.mybuz.sla.repository;

import com.mybuz.sla.model.SlaDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SlaDefinitionRepository extends JpaRepository<SlaDefinition, UUID> {
    
    Optional<SlaDefinition> findByIdAndDeletedAtIsNull(UUID id);
    
    List<SlaDefinition> findByDeletedAtIsNull();
    
    List<SlaDefinition> findByIsActiveTrueAndDeletedAtIsNull();
    
    @Query("SELECT s FROM SlaDefinition s WHERE s.entityType = :entityType " +
           "AND (s.priority = :priority OR s.priority IS NULL) " +
           "AND (s.caseType = :caseType OR s.caseType IS NULL) " +
           "AND s.isActive = true AND s.deletedAt IS NULL " +
           "ORDER BY s.priority DESC NULLS LAST")
    List<SlaDefinition> findMatchingSla(
            @Param("entityType") String entityType,
            @Param("priority") String priority,
            @Param("caseType") String caseType);
}

