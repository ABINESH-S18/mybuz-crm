package com.mybuz.securitygroups.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.securitygroups.dto.ACLRuleDTO;
import com.mybuz.securitygroups.dto.PermissionCheckDTO;
import com.mybuz.securitygroups.model.ACLRule;
import com.mybuz.securitygroups.repository.ACLRuleRepository;
import com.mybuz.securitygroups.repository.UserSecurityGroupRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ACLService {
    
    @Autowired
    private ACLRuleRepository aclRuleRepository;
    
    @Autowired
    private UserSecurityGroupRepository userSecurityGroupRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    public PermissionCheckDTO checkPermission(String userId, String entityType, String entityId,
                                             String resourceType, String resourceId,
                                             ACLRule.AccessLevel requestedAccess) {
        PermissionCheckDTO result = new PermissionCheckDTO();
        result.setUserId(userId);
        result.setEntityType(entityType);
        result.setEntityId(entityId);
        result.setResourceType(resourceType);
        result.setResourceId(resourceId);
        result.setRequestedAccess(requestedAccess);
        
        // Get user's security groups
        List<UUID> userGroupIds = userSecurityGroupRepository.findSecurityGroupIdsByUserId(userId);
        
        if (userGroupIds.isEmpty()) {
            result.setHasPermission(false);
            result.setReason("User is not assigned to any security groups");
            return result;
        }
        
        // Find applicable ACL rules
        List<ACLRule> applicableRules = aclRuleRepository.findApplicableRules(
            userGroupIds, entityType, entityId, resourceType, resourceId
        );
        
        if (applicableRules.isEmpty()) {
            result.setHasPermission(false);
            result.setReason("No applicable ACL rules found");
            return result;
        }
        
        // Evaluate rules in priority order (highest first)
        for (ACLRule rule : applicableRules) {
            // Check conditions if any
            if (rule.getConditions() != null && !rule.getConditions().isEmpty()) {
                if (!evaluateConditions(rule.getConditions(), userId, entityId)) {
                    continue; // Skip this rule if conditions don't match
                }
            }
            
            // Check access level
            if (hasAccessLevel(rule.getAccessLevel(), requestedAccess)) {
                result.setHasPermission(true);
                result.setAppliedRule(ruleToDTO(rule));
                return result;
            }
        }
        
        result.setHasPermission(false);
        result.setReason("No matching ACL rule grants the requested access level");
        return result;
    }
    
    private boolean evaluateConditions(String conditionsJson, String userId, String entityId) {
        try {
            Map<String, Object> conditions = objectMapper.readValue(
                conditionsJson,
                new TypeReference<Map<String, Object>>() {}
            );
            
            // Example conditions: {"owner": userId}, {"team": "teamId"}, etc.
            // This is simplified - would need more complex evaluation in production
            if (conditions.containsKey("owner")) {
                return userId.equals(conditions.get("owner"));
            }
            
            // Add more condition types as needed
            return true; // Default: allow if no specific conditions
            
        } catch (Exception e) {
            return false; // If conditions can't be parsed, deny access
        }
    }
    
    private boolean hasAccessLevel(ACLRule.AccessLevel ruleLevel, ACLRule.AccessLevel requestedLevel) {
        if (ruleLevel == ACLRule.AccessLevel.ALL) {
            return true;
        }
        
        if (ruleLevel == ACLRule.AccessLevel.NONE) {
            return false;
        }
        
        // Check hierarchy: DELETE > WRITE > READ
        return switch (requestedLevel) {
            case READ -> ruleLevel == ACLRule.AccessLevel.READ || 
                        ruleLevel == ACLRule.AccessLevel.WRITE || 
                        ruleLevel == ACLRule.AccessLevel.DELETE;
            case WRITE -> ruleLevel == ACLRule.AccessLevel.WRITE || 
                         ruleLevel == ACLRule.AccessLevel.DELETE;
            case DELETE -> ruleLevel == ACLRule.AccessLevel.DELETE;
            default -> false;
        };
    }
    
    private ACLRuleDTO ruleToDTO(ACLRule rule) {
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
}

