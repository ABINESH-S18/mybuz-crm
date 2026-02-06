package com.mybuz.securitygroups.repository;

import com.mybuz.securitygroups.model.ACLRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ACLRuleRepository extends JpaRepository<ACLRule, UUID> {
    
    List<ACLRule> findBySecurityGroupIdAndIsActiveTrueOrderByPriorityDesc(UUID  securityGroupId);
    
    @Query("SELECT a FROM ACLRule a WHERE a.securityGroupId IN :groupIds AND a.isActive = true " +
           "AND a.entityType = :entityType AND (a.entityId = :entityId OR a.entityId IS NULL) " +
           "AND a.resourceType = :resourceType AND (a.resourceId = :resourceId OR a.resourceId IS NULL) " +
           "ORDER BY a.priority DESC")
    List<ACLRule> findApplicableRules(@Param("groupIds") List<UUID> groupIds,
                                      @Param("entityType") String entityType,
                                      @Param("entityId") String entityId,
                                      @Param("resourceType") String resourceType,
                                      @Param("resourceId") String resourceId);
}

