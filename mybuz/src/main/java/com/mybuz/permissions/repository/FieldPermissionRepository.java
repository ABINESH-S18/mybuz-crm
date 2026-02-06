package com.mybuz.permissions.repository;

import com.mybuz.permissions.model.FieldPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FieldPermissionRepository extends JpaRepository<FieldPermission, UUID> {
    
    List<FieldPermission> findByEntityTypeAndIsActiveTrue(String entityType);
    
    List<FieldPermission> findByEntityTypeAndRoleIdAndIsActiveTrue(String entityType, String roleId);
    
    List<FieldPermission> findByEntityTypeAndFieldNameAndIsActiveTrue(String entityType, String fieldName);
    
    Optional<FieldPermission> findByEntityTypeAndFieldNameAndRoleId(String entityType, String fieldName, String roleId);
    
    @Query("SELECT fp FROM FieldPermission fp WHERE fp.entityType = :entityType AND fp.roleId IN :roleIds AND fp.isActive = true")
    List<FieldPermission> findByEntityTypeAndRoleIds(@Param("entityType") String entityType, @Param("roleIds") List<String> roleIds);
    
    @Modifying
    @Query("DELETE FROM FieldPermission fp WHERE fp.entityType = :entityType AND fp.roleId = :roleId")
    void deleteByEntityTypeAndRoleId(@Param("entityType") String entityType, @Param("roleId") String roleId);
    
    @Modifying
    @Query("DELETE FROM FieldPermission fp WHERE fp.entityType = :entityType AND fp.fieldName = :fieldName")
    void deleteByEntityTypeAndFieldName(@Param("entityType") String entityType, @Param("fieldName") String fieldName);
}

