package com.mybuz.securitygroups.controller;

import com.mybuz.securitygroups.dto.ACLRuleDTO;
import com.mybuz.securitygroups.dto.PermissionCheckDTO;
import com.mybuz.securitygroups.model.ACLRule;
import com.mybuz.securitygroups.service.ACLRuleService;
import com.mybuz.securitygroups.service.ACLService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/acl")
//@CrossOrigin(origins = "*")
public class ACLController {
    
    @Autowired
    private ACLRuleService aclRuleService;
    
    @Autowired
    private ACLService aclService;
    
    @GetMapping("/groups/{groupId}/rules")
    public ResponseEntity<List<ACLRuleDTO>> getACLRulesBySecurityGroup(@PathVariable UUID groupId) {
        return ResponseEntity.ok(aclRuleService.getACLRulesBySecurityGroup(groupId));
    }
    
    @GetMapping("/rules/{id}")
    public ResponseEntity<ACLRuleDTO> getACLRuleById(@PathVariable UUID id) {
        return aclRuleService.getACLRuleById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/rules")
    public ResponseEntity<ACLRuleDTO> createACLRule(@Valid @RequestBody ACLRuleDTO dto) {
        ACLRuleDTO created = aclRuleService.createACLRule(dto);
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/rules/{id}")
    public ResponseEntity<ACLRuleDTO> updateACLRule(
            @PathVariable UUID id,
            @Valid @RequestBody ACLRuleDTO dto) {
        return aclRuleService.updateACLRule(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/rules/{id}")
    public ResponseEntity<Void> deleteACLRule(@PathVariable UUID id) {
        aclRuleService.deleteACLRule(id);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/check")
    public ResponseEntity<PermissionCheckDTO> checkPermission(@RequestBody PermissionCheckDTO request) {
        PermissionCheckDTO result = aclService.checkPermission(
            request.getUserId(),
            request.getEntityType(),
            request.getEntityId(),
            request.getResourceType(),
            request.getResourceId(),
            request.getRequestedAccess()
        );
        return ResponseEntity.ok(result);
    }
}

