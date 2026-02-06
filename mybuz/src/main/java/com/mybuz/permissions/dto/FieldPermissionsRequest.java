package com.mybuz.permissions.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public class FieldPermissionsRequest {
    
    @NotBlank
    private String entityType;
    
    @NotBlank
    private String roleId;
    
    private List<String> roleIds; // For bulk operations
    
    private List<String> fieldNames;
    
    // Getters and Setters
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

