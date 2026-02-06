package com.mybuz.rbac.controller;

import com.mybuz.rbac.dto.RoleDTO;
import com.mybuz.rbac.service.RbacService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/roles")
//@CrossOrigin(origins = "*")
public class RoleController {
    
    @Autowired
    private RbacService rbacService;
    
    @GetMapping
    public ResponseEntity<List<RoleDTO>> getAllRoles(
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly) {
        
        if (activeOnly) {
            return ResponseEntity.ok(rbacService.findActiveRoles());
        }
        
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(rbacService.searchRoles(search));
        }
        
        return ResponseEntity.ok(rbacService.findAllRoles());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<RoleDTO> getRoleById(@PathVariable UUID id) {
        return rbacService.findRoleById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<RoleDTO> createRole(@Valid @RequestBody RoleDTO roleDTO) {
        RoleDTO created = rbacService.createRole(roleDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<RoleDTO> updateRole(@PathVariable UUID id,
                                                @Valid @RequestBody RoleDTO roleDTO) {
        return rbacService.updateRole(id, roleDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRole(@PathVariable UUID id) {
        if (rbacService.deleteRole(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

