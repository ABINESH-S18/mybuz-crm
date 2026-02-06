package com.mybuz.permissions.controller;

import com.mybuz.permissions.dto.FieldPermissionDTO;
import com.mybuz.permissions.dto.PermissionMatrixDTO;
import com.mybuz.permissions.model.FieldPermission;
import com.mybuz.permissions.service.FieldPermissionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/field-permissions")
public class FieldPermissionController {

    @Autowired
    private FieldPermissionService permissionService;

    @GetMapping("/entity/{entityType}")
    public ResponseEntity<List<FieldPermissionDTO>> getPermissionsByEntityType(@PathVariable String entityType) {
        return ResponseEntity.ok(permissionService.getPermissionsByEntityType(entityType));
    }

    @GetMapping("/entity/{entityType}/role/{roleId}")
    public ResponseEntity<List<FieldPermissionDTO>> getPermissionsByRole(
            @PathVariable String entityType,
            @PathVariable String roleId) {
        return ResponseEntity.ok(permissionService.getPermissionsByRole(entityType, roleId));
    }

    @GetMapping("/entity/{entityType}/role/{roleId}/map")
    public ResponseEntity<Map<String, FieldPermission.PermissionType>> getFieldPermissionsForRole(
            @PathVariable String entityType,
            @PathVariable String roleId) {
        try {
            return ResponseEntity.ok(permissionService.getFieldPermissionsForRole(entityType, roleId));
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    @PostMapping("/entity/{entityType}/roles")
    public ResponseEntity<Map<String, FieldPermission.PermissionType>> getFieldPermissionsForRoles(
            @PathVariable String entityType,
            @RequestBody List<String> roleIds) {
        return ResponseEntity.ok(permissionService.getFieldPermissionsForRoles(entityType, roleIds));
    }

    @PostMapping("/matrix")
    public ResponseEntity<PermissionMatrixDTO> getPermissionMatrix(@RequestBody PermissionMatrixRequest request) {
        PermissionMatrixDTO matrix = permissionService.getPermissionMatrix(
                request.getEntityType(),
                request.getRoleIds(),
                request.getFieldNames());
        return ResponseEntity.ok(matrix);
    }

    @PostMapping
    public ResponseEntity<FieldPermissionDTO> createPermission(@Valid @RequestBody FieldPermissionDTO dto) {
        FieldPermissionDTO created = permissionService.createPermission(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FieldPermissionDTO> updatePermission(@PathVariable UUID id,
            @Valid @RequestBody FieldPermissionDTO dto) {
        return permissionService.updatePermission(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    @PostMapping("/bulk")
    public ResponseEntity<Void> bulkUpdatePermissions(@Valid @RequestBody BulkPermissionRequest request) {
        try {
            System.out.println("Received bulk update request:");
            System.out.println("Entity Type: " + request.getEntityType());
            System.out.println("Role ID: " + request.getRoleId());
            System.out.println("Permissions: " + request.getPermissions());
            
            // Validate request
            if (request.getEntityType() == null || request.getEntityType().trim().isEmpty()) {
                throw new IllegalArgumentException("Entity type cannot be null or empty");
            }
            if (request.getRoleId() == null || request.getRoleId().trim().isEmpty()) {
                throw new IllegalArgumentException("Role ID cannot be null or empty");
            }
            if (request.getPermissions() == null || request.getPermissions().isEmpty()) {
                throw new IllegalArgumentException("Permissions cannot be null or empty");
            }
            
            // 🔥 String → Enum convert
            Map<String, FieldPermission.PermissionType> converted = new HashMap<>();

            request.getPermissions().forEach((field, value) -> {
                try {
                    System.out.println("Converting field: " + field + " = " + value);
                    converted.put(field, FieldPermission.PermissionType.valueOf(value));
                } catch (IllegalArgumentException e) {
                    System.err.println("Invalid permission type: " + value + " for field: " + field);
                    throw new IllegalArgumentException("Invalid permission type: " + value + " for field: " + field, e);
                }
            });

            permissionService.bulkUpdatePermissions(
                    request.getEntityType(),
                    request.getRoleId(),
                    converted
            );

            return ResponseEntity.ok().build();
        } catch (Exception e) {
            System.err.println("Error in bulk update: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePermission(@PathVariable UUID id) {
        permissionService.deletePermission(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/entity/{entityType}/role/{roleId}")
    public ResponseEntity<Void> deletePermissionsByRole(@PathVariable String entityType,
            @PathVariable String roleId) {
        permissionService.deletePermissionsByRole(entityType, roleId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/check/read")
    public ResponseEntity<Boolean> canRead(@RequestBody PermissionCheckRequest request) {
        boolean canRead = permissionService.canRead(
                request.getEntityType(),
                request.getFieldName(),
                request.getRoleIds());
        return ResponseEntity.ok(canRead);
    }

    @PostMapping("/check/write")
    public ResponseEntity<Boolean> canWrite(@RequestBody PermissionCheckRequest request) {
        boolean canWrite = permissionService.canWrite(
                request.getEntityType(),
                request.getFieldName(),
                request.getRoleIds());
        return ResponseEntity.ok(canWrite);
    }

    // Inner DTOs
    public static class PermissionMatrixRequest {
        private String entityType;
        private List<String> roleIds;
        private List<String> fieldNames;

        public String getEntityType() {
            return entityType;
        }

        public void setEntityType(String entityType) {
            this.entityType = entityType;
        }

        public List<String> getRoleIds() {
            return roleIds;
        }

        public void setRoleIds(List<String> roleIds) {
            this.roleIds = roleIds;
        }

        public List<String> getFieldNames() {
            return fieldNames;
        }

        public void setFieldNames(List<String> fieldNames) {
            this.fieldNames = fieldNames;
        }
    }
    public static class BulkPermissionRequest {
        private String entityType;
        private String roleId;

      
        private Map<String, String> permissions;

        public String getEntityType() {
            return entityType;
        }

        public void setEntityType(String entityType) {
            this.entityType = entityType;
        }

        public String getRoleId() {
            return roleId;
        }

        public void setRoleId(String roleId) {
            this.roleId = roleId;
        }

        public Map<String, String> getPermissions() {
            return permissions;
        }

        public void setPermissions(Map<String, String> permissions) {
            this.permissions = permissions;
        }
    }


    public static class PermissionCheckRequest {
        private String entityType;
        private String fieldName;
        private List<String> roleIds;

        public String getEntityType() {
            return entityType;
        }

        public void setEntityType(String entityType) {
            this.entityType = entityType;
        }

        public String getFieldName() {
            return fieldName;
        }

        public void setFieldName(String fieldName) {
            this.fieldName = fieldName;
        }

        public List<String> getRoleIds() {
            return roleIds;
        }

        public void setRoleIds(List<String> roleIds) {
            this.roleIds = roleIds;
        }
    }
}
