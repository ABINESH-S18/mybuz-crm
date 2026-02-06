package com.mybuz.workflow.service;

import com.mybuz.workflow.dto.WorkflowDTO;
import com.mybuz.workflow.dto.WorkflowRuleDTO;
import com.mybuz.workflow.model.Workflow;
import com.mybuz.workflow.model.WorkflowRule;
import com.mybuz.workflow.repository.WorkflowRepository;
import com.mybuz.workflow.repository.WorkflowRuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class WorkflowService {
    
    @Autowired
    private WorkflowRepository workflowRepository;
    
    @Autowired
    private WorkflowRuleRepository ruleRepository;
    
    public List<WorkflowDTO> findAll() {
        return workflowRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<WorkflowDTO> findActiveWorkflows() {
        return workflowRepository.findActiveWorkflows().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<WorkflowDTO> findById(UUID id) {
        return workflowRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }
    
    public List<WorkflowDTO> findByEntityType(String entityType) {
        return workflowRepository.findByEntityType(entityType).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<WorkflowDTO> findActiveByEntityType(String entityType) {
        return workflowRepository.findActiveByEntityType(entityType).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<WorkflowDTO> findByTriggerType(String triggerType) {
        return workflowRepository.findByTriggerType(triggerType).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<WorkflowDTO> search(String searchTerm) {
        return workflowRepository.searchWorkflows(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public WorkflowDTO create(WorkflowDTO workflowDTO) {
        Workflow workflow = convertToEntity(workflowDTO);
         workflowRepository.save(workflow);
        
        // Save rules
        if (workflowDTO.getRules() != null && !workflowDTO.getRules().isEmpty()) {
            List<WorkflowRule> rules = workflowDTO.getRules().stream()
                    .map(dto -> convertRuleToEntity(dto, workflow.getId()))
                    .collect(Collectors.toList());
            ruleRepository.saveAll(rules);
        }
        
        return convertToDTO(workflow);
    }
    
    public Optional<WorkflowDTO> update(UUID id, WorkflowDTO workflowDTO) {
        return workflowRepository.findByIdAndDeletedAtIsNull(id).map(workflow -> {
            updateEntityFromDTO(workflow, workflowDTO);
            workflow = workflowRepository.save(workflow);
            
            // Update rules
            if (workflowDTO.getRules() != null) {
                ruleRepository.deleteByWorkflowId(id);
                List<WorkflowRule> rules = workflowDTO.getRules().stream()
                        .map(dto -> convertRuleToEntity(dto, id))
                        .collect(Collectors.toList());
                ruleRepository.saveAll(rules);
            }
            
            workflow = workflowRepository.findById(id).orElse(workflow);
            return convertToDTO(workflow);
        });
    }
    
    public boolean delete(UUID id) {
        return workflowRepository.findByIdAndDeletedAtIsNull(id).map(workflow -> {
            workflow.setDeletedAt(LocalDateTime.now());
            workflowRepository.save(workflow);
            return true;
        }).orElse(false);
    }
    
    public void executeWorkflow(String entityType, String triggerType, UUID entityId, Object entityData) {
        List<Workflow> workflows = workflowRepository.findActiveByEntityType(entityType);
        
        for (Workflow workflow : workflows) {
            if (workflow.getTriggerType().equals(triggerType)) {
                if (shouldExecute(workflow, entityData)) {
                    executeRules(workflow, entityId, entityData);
                    workflow.setExecutionCount(workflow.getExecutionCount() + 1);
                    workflow.setLastExecutedAt(LocalDateTime.now());
                    workflowRepository.save(workflow);
                }
            }
        }
    }
    
    private boolean shouldExecute(Workflow workflow, Object entityData) {
        // Simple condition checking - can be enhanced with more complex logic
        if (workflow.getTriggerField() == null || workflow.getTriggerValue() == null) {
            return true; // No condition, always execute
        }
        
        // TODO: Implement actual condition checking based on entityData
        // This would require reflection or a more sophisticated approach
        return true;
    }
    
    private void executeRules(Workflow workflow, UUID entityId, Object entityData) {
        List<WorkflowRule> rules = ruleRepository.findActiveByWorkflowIdOrderBySortOrder(workflow.getId());
        
        for (WorkflowRule rule : rules) {
            if (evaluateCondition(rule, entityData)) {
                executeAction(rule, entityId, entityData);
            }
        }
    }
    
    private boolean evaluateCondition(WorkflowRule rule, Object entityData) {
        if (rule.getConditionField() == null) {
            return true; // No condition, always execute
        }
        
        // TODO: Implement actual condition evaluation
        // This would require reflection or a more sophisticated approach
        return true;
    }
    
    private void executeAction(WorkflowRule rule, UUID entityId, Object entityData) {
        // TODO: Implement action execution
        // This would integrate with other services (Email, Notification, etc.)
        // For now, this is a placeholder
        switch (rule.getActionType()) {
            case "CreateNotification":
                // Call notification service
                break;
            case "SendEmail":
                // Call email service
                break;
            case "CreateTask":
                // Call activity service
                break;
            case "UpdateField":
                // Update entity field
                break;
            case "AssignUser":
                // Assign to user
                break;
            case "ChangeStatus":
                // Change status
                break;
            default:
                // Unknown action type
                break;
        }
    }
    
    private WorkflowDTO convertToDTO(Workflow workflow) {
        WorkflowDTO dto = new WorkflowDTO();
        dto.setId(workflow.getId().toString());
        dto.setName(workflow.getName());
        dto.setDescription(workflow.getDescription());
        dto.setEntityType(workflow.getEntityType());
        dto.setTriggerType(workflow.getTriggerType());
        dto.setTriggerField(workflow.getTriggerField());
        dto.setTriggerValue(workflow.getTriggerValue());
        dto.setStatus(workflow.getStatus());
        dto.setIsActive(workflow.getIsActive());
        dto.setExecutionCount(workflow.getExecutionCount());
        dto.setLastExecutedAt(workflow.getLastExecutedAt());
        
        // Load rules
        List<WorkflowRuleDTO> rules = ruleRepository.findByWorkflowId(workflow.getId()).stream()
                .map(this::convertRuleToDTO)
                .collect(Collectors.toList());
        dto.setRules(rules);
        
        dto.setCreatedAt(workflow.getCreatedAt());
        dto.setUpdatedAt(workflow.getUpdatedAt());
        return dto;
    }
    
    private Workflow convertToEntity(WorkflowDTO dto) {
        Workflow workflow = new Workflow();
        updateEntityFromDTO(workflow, dto);
        return workflow;
    }
    
    private void updateEntityFromDTO(Workflow workflow, WorkflowDTO dto) {
        if (dto.getName() != null) workflow.setName(dto.getName());
        if (dto.getDescription() != null) workflow.setDescription(dto.getDescription());
        if (dto.getEntityType() != null) workflow.setEntityType(dto.getEntityType());
        if (dto.getTriggerType() != null) workflow.setTriggerType(dto.getTriggerType());
        if (dto.getTriggerField() != null) workflow.setTriggerField(dto.getTriggerField());
        if (dto.getTriggerValue() != null) workflow.setTriggerValue(dto.getTriggerValue());
        if (dto.getStatus() != null) workflow.setStatus(dto.getStatus());
        if (dto.getIsActive() != null) workflow.setIsActive(dto.getIsActive());
    }
    
    private WorkflowRuleDTO convertRuleToDTO(WorkflowRule rule) {
        WorkflowRuleDTO dto = new WorkflowRuleDTO();
        dto.setId(rule.getId().toString());
        dto.setActionType(rule.getActionType());
        dto.setActionConfig(rule.getActionConfig());
        dto.setConditionField(rule.getConditionField());
        dto.setConditionOperator(rule.getConditionOperator());
        dto.setConditionValue(rule.getConditionValue());
        dto.setSortOrder(rule.getSortOrder());
        dto.setIsActive(rule.getIsActive());
        return dto;
    }
    
    private WorkflowRule convertRuleToEntity(WorkflowRuleDTO dto, UUID workflowId) {
        WorkflowRule rule = new WorkflowRule();
        rule.setWorkflowId(workflowId);
        if (dto.getActionType() != null) rule.setActionType(dto.getActionType());
        if (dto.getActionConfig() != null) rule.setActionConfig(dto.getActionConfig());
        if (dto.getConditionField() != null) rule.setConditionField(dto.getConditionField());
        if (dto.getConditionOperator() != null) rule.setConditionOperator(dto.getConditionOperator());
        if (dto.getConditionValue() != null) rule.setConditionValue(dto.getConditionValue());
        if (dto.getSortOrder() != null) rule.setSortOrder(dto.getSortOrder());
        if (dto.getIsActive() != null) rule.setIsActive(dto.getIsActive());
        return rule;
    }
}

