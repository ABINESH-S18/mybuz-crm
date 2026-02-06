package com.mybuz.workflow.repository;

import com.mybuz.workflow.model.Workflow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WorkflowRepository extends JpaRepository<Workflow, UUID> {
    
    Optional<Workflow> findByIdAndDeletedAtIsNull(UUID id);
    
    List<Workflow> findByDeletedAtIsNull();
    
    @Query("SELECT w FROM Workflow w WHERE w.deletedAt IS NULL AND w.isActive = true AND w.status = 'Active'")
    List<Workflow> findActiveWorkflows();
    
    @Query("SELECT w FROM Workflow w WHERE w.deletedAt IS NULL AND w.entityType = :entityType")
    List<Workflow> findByEntityType(@Param("entityType") String entityType);
    
    @Query("SELECT w FROM Workflow w WHERE w.deletedAt IS NULL AND w.entityType = :entityType AND w.isActive = true AND w.status = 'Active'")
    List<Workflow> findActiveByEntityType(@Param("entityType") String entityType);
    
    @Query("SELECT w FROM Workflow w WHERE w.deletedAt IS NULL AND w.triggerType = :triggerType")
    List<Workflow> findByTriggerType(@Param("triggerType") String triggerType);
    
    @Query("SELECT w FROM Workflow w WHERE w.deletedAt IS NULL AND " +
           "(LOWER(w.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(w.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Workflow> searchWorkflows(@Param("search") String search);
}

