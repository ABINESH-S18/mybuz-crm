package com.mybuz.securitygroups.repository;

import com.mybuz.securitygroups.model.UserSecurityGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserSecurityGroupRepository extends JpaRepository<UserSecurityGroup, UUID> {
    
    List<UserSecurityGroup> findByUserId(String userId);
    
    List<UserSecurityGroup> findBySecurityGroupId(UUID securityGroupId);
    
    @Query("SELECT usg.securityGroupId FROM UserSecurityGroup usg WHERE usg.userId = :userId")
    List<UUID> findSecurityGroupIdsByUserId(@Param("userId") String userId);
    
    @Modifying
    @Query("DELETE FROM UserSecurityGroup usg WHERE usg.userId = :userId AND usg.securityGroupId = :groupId")
    void removeUserFromGroup(@Param("userId") String userId, @Param("groupId") UUID groupId);
}

