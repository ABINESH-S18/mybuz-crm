package com.mybuz.rbac.repository;

import com.mybuz.rbac.model.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, UUID> {
    
    Optional<Permission> findByIdAndDeletedAtIsNull(UUID id);
    
    Optional<Permission> findByResourceAndActionAndDeletedAtIsNull(String resource, String action);
    
    List<Permission> findByDeletedAtIsNull();
    
    @Query("SELECT p FROM Permission p WHERE p.deletedAt IS NULL AND p.resource = :resource")
    List<Permission> findByResource(@Param("resource") String resource);
    
    @Query("SELECT DISTINCT p.resource FROM Permission p WHERE p.deletedAt IS NULL ORDER BY p.resource ASC")
    List<String> findDistinctResources();
    
    @Query("SELECT p FROM Permission p WHERE p.deletedAt IS NULL AND " +
           "(LOWER(p.resource) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.action) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Permission> searchPermissions(@Param("search") String search);
}

