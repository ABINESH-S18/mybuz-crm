package com.mybuz.workflow.repository;

import com.mybuz.workflow.model.WorkflowRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface WorkflowRuleRepository extends JpaRepository<WorkflowRule, UUID> {
    
    List<WorkflowRule> findByWorkflowId(UUID workflowId);
    
    @Query("SELECT r FROM WorkflowRule r WHERE r.workflowId = :workflowId AND r.isActive = true ORDER BY r.sortOrder ASC")
    List<WorkflowRule> findActiveByWorkflowIdOrderBySortOrder(@Param("workflowId") UUID workflowId);
    
    void deleteByWorkflowId(UUID workflowId);
}

