package com.mybuz.rbac.repository;

import com.mybuz.rbac.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {
    
    Optional<Role> findByIdAndDeletedAtIsNull(UUID id);
    
    Optional<Role> findByNameAndDeletedAtIsNull(String name);
    
    List<Role> findByDeletedAtIsNull();
    
    @Query("SELECT r FROM Role r WHERE r.deletedAt IS NULL AND r.isActive = true")
    List<Role> findActiveRoles();
    
    @Query("SELECT r FROM Role r WHERE r.deletedAt IS NULL AND " +
           "(LOWER(r.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(r.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Role> searchRoles(@Param("search") String search);
}

