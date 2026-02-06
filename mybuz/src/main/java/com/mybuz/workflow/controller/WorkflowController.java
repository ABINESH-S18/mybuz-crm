package com.mybuz.workflow.controller;

import com.mybuz.workflow.dto.WorkflowDTO;
import com.mybuz.workflow.service.WorkflowService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/workflows")
//@CrossOrigin(origins = "*")
public class WorkflowController {
    
    @Autowired
    private WorkflowService workflowService;
    
    @GetMapping
    public ResponseEntity<List<WorkflowDTO>> getAllWorkflows(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String triggerType,
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly) {
        
        if (activeOnly) {
            return ResponseEntity.ok(workflowService.findActiveWorkflows());
        }
        
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(workflowService.search(search));
        }
        
        if (entityType != null && !entityType.isEmpty()) {
            return ResponseEntity.ok(workflowService.findByEntityType(entityType));
        }
        
        if (triggerType != null && !triggerType.isEmpty()) {
            return ResponseEntity.ok(workflowService.findByTriggerType(triggerType));
        }
        
        return ResponseEntity.ok(workflowService.findAll());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<WorkflowDTO> getWorkflowById(@PathVariable UUID id) {
        return workflowService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<WorkflowDTO> createWorkflow(@Valid @RequestBody WorkflowDTO workflowDTO) {
        WorkflowDTO created = workflowService.create(workflowDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<WorkflowDTO> updateWorkflow(@PathVariable UUID id,
                                                       @Valid @RequestBody WorkflowDTO workflowDTO) {
        return workflowService.update(id, workflowDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWorkflow(@PathVariable UUID id) {
        if (workflowService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping("/execute")
    public ResponseEntity<Void> executeWorkflow(@RequestParam String entityType,
                                                  @RequestParam String triggerType,
                                                  @RequestParam UUID entityId,
                                                  @RequestBody(required = false) Object entityData) {
        workflowService.executeWorkflow(entityType, triggerType, entityId, entityData);
        return ResponseEntity.ok().build();
    }
}

