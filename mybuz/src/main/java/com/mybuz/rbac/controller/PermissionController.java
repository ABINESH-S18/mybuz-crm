package com.mybuz.rbac.controller;

import com.mybuz.rbac.dto.PermissionDTO;
import com.mybuz.rbac.service.RbacService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/permissions")
//@CrossOrigin(origins = "*")
public class PermissionController {
    
    @Autowired
    private RbacService rbacService;
    
    @GetMapping
    public ResponseEntity<List<PermissionDTO>> getAllPermissions(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String resource) {
        
        if (resource != null && !resource.isEmpty()) {
            return ResponseEntity.ok(rbacService.findByResource(resource));
        }
        
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(rbacService.searchPermissions(search));
        }
        
        return ResponseEntity.ok(rbacService.findAllPermissions());
    }
    
    @GetMapping("/resources")
    public ResponseEntity<List<String>> getResources() {
        return ResponseEntity.ok(rbacService.getResources());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<PermissionDTO> getPermissionById(@PathVariable UUID id) {
        return rbacService.findPermissionById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<PermissionDTO> createPermission(@Valid @RequestBody PermissionDTO permissionDTO) {
        PermissionDTO created = rbacService.createPermission(permissionDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<PermissionDTO> updatePermission(@PathVariable UUID id,
                                                             @Valid @RequestBody PermissionDTO permissionDTO) {
        return rbacService.updatePermission(id, permissionDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePermission(@PathVariable UUID id) {
        if (rbacService.deletePermission(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

