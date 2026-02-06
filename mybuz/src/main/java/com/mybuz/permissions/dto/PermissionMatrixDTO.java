package com.mybuz.permissions.dto;

import com.mybuz.permissions.model.FieldPermission;
import java.util.Map;

public class PermissionMatrixDTO {
    private String entityType;
    private Map<String, Map<String, FieldPermission.PermissionType>> matrix; // fieldName -> roleId -> permissionType
    
    // Getters and Setters
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public Map<String, Map<String, FieldPermission.PermissionType>> getMatrix() {
        return matrix;
    }
    
    public void setMatrix(Map<String, Map<String, FieldPermission.PermissionType>> matrix) {
        this.matrix = matrix;
    }
}

