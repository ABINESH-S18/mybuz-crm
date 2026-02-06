package com.mybuz.securitygroups.service;

import com.mybuz.securitygroups.dto.ACLRuleDTO;
import com.mybuz.securitygroups.dto.SecurityGroupDTO;
import com.mybuz.securitygroups.model.SecurityGroup;
import com.mybuz.securitygroups.repository.ACLRuleRepository;
import com.mybuz.securitygroups.repository.SecurityGroupRepository;
import com.mybuz.securitygroups.repository.UserSecurityGroupRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class SecurityGroupService {
    
    @Autowired
    private SecurityGroupRepository securityGroupRepository;
    
    @Autowired
    private ACLRuleRepository aclRuleRepository;
    
    @Autowired
    private UserSecurityGroupRepository userSecurityGroupRepository;
    
    public List<SecurityGroupDTO> getAllSecurityGroups() {
        return securityGroupRepository.findByIsActiveTrueOrderByGroupNameAsc()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<SecurityGroupDTO> getSecurityGroupById(UUID id) {
        return securityGroupRepository.findById(id)
                .map(this::toDTOWithDetails);
    }
    
    public SecurityGroupDTO createSecurityGroup(SecurityGroupDTO dto) {
        // Check if group name already exists
        if (securityGroupRepository.findByGroupName(dto.getGroupName()).isPresent()) {
            throw new IllegalArgumentException("Security group name already exists");
        }
        
        SecurityGroup securityGroup = toEntity(dto);
        securityGroup = securityGroupRepository.save(securityGroup);
        return toDTO(securityGroup);
    }
    
    public Optional<SecurityGroupDTO> updateSecurityGroup(UUID id, SecurityGroupDTO dto) {
        return securityGroupRepository.findById(id).map(existing -> {
            // Check if name is being changed and if it conflicts
            if (!existing.getGroupName().equals(dto.getGroupName())) {
                if (securityGroupRepository.findByGroupName(dto.getGroupName()).isPresent()) {
                    throw new IllegalArgumentException("Security group name already exists");
                }
            }
            
            if (existing.getIsSystem()) {
                throw new IllegalArgumentException("System security groups cannot be modified");
            }
            
            existing.setGroupName(dto.getGroupName());
            existing.setDescription(dto.getDescription());
            existing.setIsActive(dto.getIsActive());
            
            existing = securityGroupRepository.save(existing);
            return toDTO(existing);
        });
    }
    
    public void deleteSecurityGroup(UUID id) {
        securityGroupRepository.findById(id).ifPresent(group -> {
            if (group.getIsSystem()) {
                throw new IllegalArgumentException("System security groups cannot be deleted");
            }
            securityGroupRepository.delete(group);
        });
    }
    
    public void addUserToGroup(UUID groupId, String userId, Boolean isPrimary) {
        // Check if user is already in group
        List<UUID> userGroups = userSecurityGroupRepository.findSecurityGroupIdsByUserId(userId);
        if (userGroups.contains(groupId)) {
            throw new IllegalArgumentException("User is already in this security group");
        }
        
        com.mybuz.securitygroups.model.UserSecurityGroup userGroup = 
            new com.mybuz.securitygroups.model.UserSecurityGroup();
        userGroup.setUserId(userId);
        userGroup.setSecurityGroupId(groupId);
        userGroup.setIsPrimary(isPrimary != null && isPrimary);
        userSecurityGroupRepository.save(userGroup);
    }
    
    public void removeUserFromGroup(UUID groupId, String userId) {
        userSecurityGroupRepository.removeUserFromGroup(userId, groupId);
    }
    
    public List<UUID> getUserSecurityGroups(String userId) {
        return userSecurityGroupRepository.findSecurityGroupIdsByUserId(userId);
    }
    
    private SecurityGroupDTO toDTO(SecurityGroup group) {
        SecurityGroupDTO dto = new SecurityGroupDTO();
        dto.setId(group.getId());
        dto.setGroupName(group.getGroupName());
        dto.setDescription(group.getDescription());
        dto.setIsActive(group.getIsActive());
        dto.setIsSystem(group.getIsSystem());
        dto.setCreatedAt(group.getCreatedAt());
        dto.setUpdatedAt(group.getUpdatedAt());
        
        // Get user count
        long userCount = userSecurityGroupRepository.findBySecurityGroupId(group.getId()).size();
        dto.setUserCount((int) userCount);
        
        return dto;
    }
    
    private SecurityGroupDTO toDTOWithDetails(SecurityGroup group) {
        SecurityGroupDTO dto = toDTO(group);
        
        // Get ACL rules
        List<ACLRuleDTO> rules = aclRuleRepository
        		.findBySecurityGroupIdAndIsActiveTrueOrderByPriorityDesc(group.getId())
        	    .stream() .map(this::ruleToDTO)
                .collect(Collectors.toList());
        dto.setAclRules(rules);
        
        return dto;
    }
    
    private ACLRuleDTO ruleToDTO(com.mybuz.securitygroups.model.ACLRule rule) {
        ACLRuleDTO dto = new ACLRuleDTO();
        dto.setId(rule.getId());
        dto.setSecurityGroupId(rule.getSecurityGroupId());
        dto.setEntityType(rule.getEntityType());
        dto.setEntityId(rule.getEntityId());
        dto.setResourceType(rule.getResourceType());
        dto.setResourceId(rule.getResourceId());
        dto.setAccessLevel(rule.getAccessLevel());
        dto.setFieldAccess(rule.getFieldAccess());
        dto.setConditions(rule.getConditions());
        dto.setPriority(rule.getPriority());
        dto.setIsActive(rule.getIsActive());
        dto.setCreatedAt(rule.getCreatedAt());
        dto.setUpdatedAt(rule.getUpdatedAt());
        return dto;
    }
    
    private SecurityGroup toEntity(SecurityGroupDTO dto) {
        SecurityGroup group = new SecurityGroup();
        group.setGroupName(dto.getGroupName());
        group.setDescription(dto.getDescription());
        group.setIsActive(dto.getIsActive());
        group.setIsSystem(dto.getIsSystem());
        return group;
    }
}

