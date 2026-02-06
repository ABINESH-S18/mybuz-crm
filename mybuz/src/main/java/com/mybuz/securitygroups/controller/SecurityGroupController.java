package com.mybuz.securitygroups.controller;

import com.mybuz.securitygroups.dto.SecurityGroupDTO;
import com.mybuz.securitygroups.service.SecurityGroupService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/security-groups")
//@CrossOrigin(origins = "*")
public class SecurityGroupController {
    
    @Autowired
    private SecurityGroupService securityGroupService;
    
    @GetMapping
    public ResponseEntity<List<SecurityGroupDTO>> getAllSecurityGroups() {
        return ResponseEntity.ok(securityGroupService.getAllSecurityGroups());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<SecurityGroupDTO> getSecurityGroupById(@PathVariable UUID id) {
        return securityGroupService.getSecurityGroupById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<SecurityGroupDTO> createSecurityGroup(@Valid @RequestBody SecurityGroupDTO dto) {
        try {
            SecurityGroupDTO created = securityGroupService.createSecurityGroup(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<SecurityGroupDTO> updateSecurityGroup(
            @PathVariable UUID id,
            @Valid @RequestBody SecurityGroupDTO dto) {
        try {
            return securityGroupService.updateSecurityGroup(id, dto)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSecurityGroup(@PathVariable UUID id) {
        try {
            securityGroupService.deleteSecurityGroup(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PostMapping("/{id}/users/{userId}")
    public ResponseEntity<Void> addUserToGroup(
            @PathVariable UUID id,
            @PathVariable String userId,
            @RequestParam(required = false, defaultValue = "false") Boolean isPrimary) {
        try {
            securityGroupService.addUserToGroup(id, userId, isPrimary);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @DeleteMapping("/{id}/users/{userId}")
    public ResponseEntity<Void> removeUserFromGroup(
            @PathVariable UUID id,
            @PathVariable String userId) {
        securityGroupService.removeUserFromGroup(id, userId);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/users/{userId}")
    public ResponseEntity<List<java.util.UUID>> getUserSecurityGroups(@PathVariable String userId) {
        return ResponseEntity.ok(securityGroupService.getUserSecurityGroups(userId));
    }
}

