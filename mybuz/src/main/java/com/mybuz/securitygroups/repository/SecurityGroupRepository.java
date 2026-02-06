package com.mybuz.securitygroups.repository;

import com.mybuz.securitygroups.model.SecurityGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SecurityGroupRepository extends JpaRepository<SecurityGroup, UUID> {
    
    List<SecurityGroup> findByIsActiveTrueOrderByGroupNameAsc();
    
    Optional<SecurityGroup> findByGroupName(String groupName);
    
    List<SecurityGroup> findByIsSystemTrue();
}

