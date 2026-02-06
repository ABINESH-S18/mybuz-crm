package com.mybuz.securitygroups.service;

import com.mybuz.securitygroups.dto.ACLRuleDTO;
import com.mybuz.securitygroups.model.ACLRule;
import com.mybuz.securitygroups.repository.ACLRuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ACLRuleService {
    
    @Autowired
    private ACLRuleRepository aclRuleRepository;
    
    public List<ACLRuleDTO> getACLRulesBySecurityGroup(UUID securityGroupId) {
    	return aclRuleRepository
    	        .findBySecurityGroupIdAndIsActiveTrueOrderByPriorityDesc(securityGroupId)
    	        .stream()
    	             .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<ACLRuleDTO> getACLRuleById(UUID id) {
        return aclRuleRepository.findById(id)
                .map(this::toDTO);
    }
    
    public ACLRuleDTO createACLRule(ACLRuleDTO dto) {
        ACLRule rule = toEntity(dto);
        rule = aclRuleRepository.save(rule);
        return toDTO(rule);
    }
    
    public Optional<ACLRuleDTO> updateACLRule(UUID id, ACLRuleDTO dto) {
        return aclRuleRepository.findById(id).map(existing -> {
            existing.setEntityType(dto.getEntityType());
            existing.setEntityId(dto.getEntityId());
            existing.setResourceType(dto.getResourceType());
            existing.setResourceId(dto.getResourceId());
            existing.setAccessLevel(dto.getAccessLevel());
            existing.setFieldAccess(dto.getFieldAccess());
            existing.setConditions(dto.getConditions());
            existing.setPriority(dto.getPriority());
            existing.setIsActive(dto.getIsActive());
            
            existing = aclRuleRepository.save(existing);
            return toDTO(existing);
        });
    }
    
    public void deleteACLRule(UUID id) {
        aclRuleRepository.deleteById(id);
    }
    
    private ACLRuleDTO toDTO(ACLRule rule) {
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
    
    private ACLRule toEntity(ACLRuleDTO dto) {
        ACLRule rule = new ACLRule();
        rule.setSecurityGroupId(dto.getSecurityGroupId());
        rule.setEntityType(dto.getEntityType());
        rule.setEntityId(dto.getEntityId());
        rule.setResourceType(dto.getResourceType());
        rule.setResourceId(dto.getResourceId());
        rule.setAccessLevel(dto.getAccessLevel());
        rule.setFieldAccess(dto.getFieldAccess());
        rule.setConditions(dto.getConditions());
        rule.setPriority(dto.getPriority());
        rule.setIsActive(dto.getIsActive());
        return rule;
    }
}

