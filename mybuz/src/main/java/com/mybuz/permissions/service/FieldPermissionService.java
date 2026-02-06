package com.mybuz.permissions.service;

import com.mybuz.permissions.dto.FieldPermissionDTO;
import com.mybuz.permissions.dto.PermissionMatrixDTO;
import com.mybuz.permissions.model.FieldPermission;
import com.mybuz.permissions.repository.FieldPermissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class FieldPermissionService {
    
    @Autowired
    private FieldPermissionRepository permissionRepository;
    
    public List<FieldPermissionDTO> getPermissionsByEntityType(String entityType) {
        return permissionRepository.findByEntityTypeAndIsActiveTrue(entityType)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<FieldPermissionDTO> getPermissionsByRole(String entityType, String roleId) {
        return permissionRepository.findByEntityTypeAndRoleIdAndIsActiveTrue(entityType, roleId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public Map<String, FieldPermission.PermissionType> getFieldPermissionsForRole(String entityType, String roleId) {
        return permissionRepository.findByEntityTypeAndRoleIdAndIsActiveTrue(entityType, roleId)
                .stream()
                .collect(Collectors.toMap(
                    FieldPermission::getFieldName,
                    FieldPermission::getPermissionType,
                    (existing, replacement) -> existing // Keep first if duplicate
                ));
    }
    
    public Map<String, FieldPermission.PermissionType> getFieldPermissionsForRoles(String entityType, List<String> roleIds) {
        // Get permissions for all roles and merge (most permissive wins)
        List<FieldPermission> permissions = permissionRepository.findByEntityTypeAndRoleIds(entityType, roleIds);
        
        Map<String, FieldPermission.PermissionType> result = new HashMap<>();
        
        for (FieldPermission permission : permissions) {
            String fieldName = permission.getFieldName();
            FieldPermission.PermissionType currentType = result.get(fieldName);
            FieldPermission.PermissionType newType = permission.getPermissionType();
            
            // Most permissive wins: READ_WRITE > READ_ONLY > HIDDEN
            if (currentType == null || isMorePermissive(newType, currentType)) {
                result.put(fieldName, newType);
            }
        }
        
        return result;
    }
    
    public PermissionMatrixDTO getPermissionMatrix(String entityType, List<String> roleIds, List<String> fieldNames) {
        PermissionMatrixDTO matrix = new PermissionMatrixDTO();
        matrix.setEntityType(entityType);
        
        Map<String, Map<String, FieldPermission.PermissionType>> matrixMap = new HashMap<>();
        
        for (String fieldName : fieldNames) {
            Map<String, FieldPermission.PermissionType> rolePermissions = new HashMap<>();
            
            for (String roleId : roleIds) {
                Optional<FieldPermission> permission = permissionRepository
                        .findByEntityTypeAndFieldNameAndRoleId(entityType, fieldName, roleId);
                
                if (permission.isPresent() && permission.get().getIsActive()) {
                    rolePermissions.put(roleId, permission.get().getPermissionType());
                } else {
                    // Default permission (READ_WRITE if not specified)
                    rolePermissions.put(roleId, FieldPermission.PermissionType.READ_WRITE);
                }
            }
            
            matrixMap.put(fieldName, rolePermissions);
        }
        
        matrix.setMatrix(matrixMap);
        return matrix;
    }
    
    public FieldPermissionDTO createPermission(FieldPermissionDTO dto) {
        // Check if permission already exists
        Optional<FieldPermission> existing = permissionRepository.findByEntityTypeAndFieldNameAndRoleId(
            dto.getEntityType(), dto.getFieldName(), dto.getRoleId());
        
        if (existing.isPresent()) {
            // Update existing
            FieldPermission permission = existing.get();
            permission.setPermissionType(dto.getPermissionType());
            permission.setIsActive(dto.getIsActive());
            permission = permissionRepository.save(permission);
            return toDTO(permission);
        } else {
            // Create new
            FieldPermission permission = toEntity(dto);
            permission = permissionRepository.save(permission);
            return toDTO(permission);
        }
    }
    
    public void bulkUpdatePermissions(String entityType, String roleId, Map<String, FieldPermission.PermissionType> permissions) {
        // Delete existing permissions for this role and entity
        permissionRepository.deleteByEntityTypeAndRoleId(entityType, roleId);
        
        // Create new permissions
        for (Map.Entry<String, FieldPermission.PermissionType> entry : permissions.entrySet()) {
            FieldPermission permission = new FieldPermission();
            permission.setEntityType(entityType);
            permission.setFieldName(entry.getKey());
            permission.setRoleId(roleId);
            permission.setPermissionType(entry.getValue());
            permission.setIsActive(true);
            permission.setCreatedAt(java.time.LocalDateTime.now());
            permission.setUpdatedAt(java.time.LocalDateTime.now());
            permissionRepository.save(permission);
        }
    }
    
    public Optional<FieldPermissionDTO> updatePermission(UUID id, FieldPermissionDTO dto) {
        return permissionRepository.findById(id).map(existing -> {
            existing.setPermissionType(dto.getPermissionType());
            existing.setIsActive(dto.getIsActive());
            existing = permissionRepository.save(existing);
            return toDTO(existing);
        });
    }
    
    public void deletePermission(UUID id) {
        permissionRepository.deleteById(id);
    }
    
    public void deletePermissionsByRole(String entityType, String roleId) {
        permissionRepository.deleteByEntityTypeAndRoleId(entityType, roleId);
    }
    
    public boolean canRead(String entityType, String fieldName, List<String> roleIds) {
        Map<String, FieldPermission.PermissionType> permissions = getFieldPermissionsForRoles(entityType, roleIds);
        FieldPermission.PermissionType permission = permissions.get(fieldName);
        return permission == null || 
               permission == FieldPermission.PermissionType.READ_ONLY || 
               permission == FieldPermission.PermissionType.READ_WRITE ||
               permission == FieldPermission.PermissionType.REQUIRED;
    }
    
    public boolean canWrite(String entityType, String fieldName, List<String> roleIds) {
        Map<String, FieldPermission.PermissionType> permissions = getFieldPermissionsForRoles(entityType, roleIds);
        FieldPermission.PermissionType permission = permissions.get(fieldName);
        return permission == null || 
               permission == FieldPermission.PermissionType.READ_WRITE ||
               permission == FieldPermission.PermissionType.REQUIRED;
    }
    
    public boolean isHidden(String entityType, String fieldName, List<String> roleIds) {
        Map<String, FieldPermission.PermissionType> permissions = getFieldPermissionsForRoles(entityType, roleIds);
        FieldPermission.PermissionType permission = permissions.get(fieldName);
        return permission == FieldPermission.PermissionType.HIDDEN;
    }
    
    public boolean isRequired(String entityType, String fieldName, List<String> roleIds) {
        Map<String, FieldPermission.PermissionType> permissions = getFieldPermissionsForRoles(entityType, roleIds);
        FieldPermission.PermissionType permission = permissions.get(fieldName);
        return permission == FieldPermission.PermissionType.REQUIRED;
    }
    
    private boolean isMorePermissive(FieldPermission.PermissionType type1, FieldPermission.PermissionType type2) {
        // Order: READ_WRITE > READ_ONLY > HIDDEN
        int order1 = getPermissionOrder(type1);
        int order2 = getPermissionOrder(type2);
        return order1 > order2;
    }
    
    private int getPermissionOrder(FieldPermission.PermissionType type) {
        switch (type) {
            case READ_WRITE:
            case REQUIRED:
                return 3;
            case READ_ONLY:
                return 2;
            case HIDDEN:
                return 1;
            default:
                return 0;
        }
    }
    
    private FieldPermissionDTO toDTO(FieldPermission permission) {
        FieldPermissionDTO dto = new FieldPermissionDTO();
        dto.setId(permission.getId());
        dto.setEntityType(permission.getEntityType());
        dto.setFieldName(permission.getFieldName());
        dto.setRoleId(permission.getRoleId());
        dto.setPermissionType(permission.getPermissionType());
        dto.setIsActive(permission.getIsActive());
        dto.setCreatedBy(permission.getCreatedBy());
        dto.setCreatedAt(permission.getCreatedAt());
        dto.setUpdatedAt(permission.getUpdatedAt());
        return dto;
    }
    
    private FieldPermission toEntity(FieldPermissionDTO dto) {
        FieldPermission permission = new FieldPermission();
        permission.setEntityType(dto.getEntityType());
        permission.setFieldName(dto.getFieldName());
        permission.setRoleId(dto.getRoleId());
        permission.setPermissionType(dto.getPermissionType());
        permission.setIsActive(dto.getIsActive());
        permission.setCreatedBy(dto.getCreatedBy());
        return permission;
    }
}

