package com.mybuz.rbac.controller;

import com.mybuz.rbac.dto.UserRoleDTO;
import com.mybuz.rbac.service.RbacService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/user-roles")
//@CrossOrigin(origins = "*")
public class UserRoleController {
    
    @Autowired
    private RbacService rbacService;
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<UserRoleDTO>> getUserRoles(@PathVariable UUID userId) {
        return ResponseEntity.ok(rbacService.getUserRoles(userId));
    }
    
    @PostMapping("/user/{userId}/role/{roleId}")
    public ResponseEntity<UserRoleDTO> assignRoleToUser(@PathVariable UUID userId,
                                                           @PathVariable UUID roleId) {
        UserRoleDTO assigned = rbacService.assignRoleToUser(userId, roleId);
        return ResponseEntity.status(HttpStatus.CREATED).body(assigned);
    }
    
    @DeleteMapping("/user/{userId}/role/{roleId}")
    public ResponseEntity<Void> removeRoleFromUser(@PathVariable UUID userId,
                                                      @PathVariable UUID roleId) {
        rbacService.removeRoleFromUser(userId, roleId);
        return ResponseEntity.noContent().build();
    }
    
    @DeleteMapping("/user/{userId}")
    public ResponseEntity<Void> removeAllRolesFromUser(@PathVariable UUID userId) {
        rbacService.removeAllRolesFromUser(userId);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/user/{userId}/permissions")
    public ResponseEntity<Set<String>> getUserPermissions(@PathVariable UUID userId) {
        return ResponseEntity.ok(rbacService.getUserPermissions(userId));
    }
    
    @GetMapping("/user/{userId}/check")
    public ResponseEntity<Boolean> checkPermission(@PathVariable UUID userId,
                                                     @RequestParam String resource,
                                                     @RequestParam String action) {
        boolean hasPermission = rbacService.hasPermission(userId, resource, action);
        return ResponseEntity.ok(hasPermission);
    }
}

