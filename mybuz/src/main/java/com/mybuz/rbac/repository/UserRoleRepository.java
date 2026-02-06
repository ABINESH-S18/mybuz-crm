package com.mybuz.rbac.repository;

import com.mybuz.rbac.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, UUID> {
    
    List<UserRole> findByUserId(UUID userId);
    
    @Query("SELECT ur.roleId FROM UserRole ur WHERE ur.userId = :userId")
    List<UUID> findRoleIdsByUserId(@Param("userId") UUID userId);
    
    Optional<UserRole> findByUserIdAndRoleId(UUID userId, UUID roleId);
    
    void deleteByUserId(UUID userId);
    
    void deleteByUserIdAndRoleId(UUID userId, UUID roleId);
    
    @Query("SELECT COUNT(ur) FROM UserRole ur WHERE ur.roleId = :roleId")
    Long countByRoleId(@Param("roleId") UUID roleId);
}

