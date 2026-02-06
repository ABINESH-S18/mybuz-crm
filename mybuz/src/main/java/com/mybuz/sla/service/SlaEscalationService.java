package com.mybuz.sla.service;

import com.mybuz.sla.model.SlaDefinition;
import com.mybuz.sla.model.SlaEscalationHistory;
import com.mybuz.sla.model.SlaEscalationRule;
import com.mybuz.sla.model.SlaTracking;
import com.mybuz.sla.repository.SlaDefinitionRepository;
import com.mybuz.sla.repository.SlaEscalationHistoryRepository;
import com.mybuz.sla.repository.SlaTrackingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class SlaEscalationService {
    
    @Autowired
    private SlaTrackingRepository slaTrackingRepository;
    
    @Autowired
    private SlaDefinitionRepository slaDefinitionRepository;
    
    @Autowired
    private SlaEscalationHistoryRepository escalationHistoryRepository;
    
    @Scheduled(fixedRate = 60000) // Run every minute
    public void checkAndEscalate() {
        LocalDateTime now = LocalDateTime.now();
        
        // Find all active SLA tracking records
        List<SlaTracking> activeTrackings = slaTrackingRepository.findAll().stream()
                .filter(t -> t.getFirstResponseStatus() == null || "Pending".equals(t.getFirstResponseStatus()) ||
                            t.getResolutionStatus() == null || "Pending".equals(t.getResolutionStatus()))
                .toList();
        
        for (SlaTracking tracking : activeTrackings) {
            checkEscalationRules(tracking, now);
        }
    }
    
    private void checkEscalationRules(SlaTracking tracking, LocalDateTime now) {
        if (tracking.getSlaDefinition() == null) {
            return;
        }
        
        SlaDefinition definition = slaDefinitionRepository.findById(tracking.getSlaDefinition().getId())
                .orElse(null);
        
        if (definition == null || definition.getEscalationRules() == null) {
            return;
        }
        
        LocalDateTime entityCreated = tracking.getCreatedAt();
        Duration elapsed = Duration.between(entityCreated, now);
        long elapsedMinutes = elapsed.toMinutes();
        
        // Check each escalation rule
        for (SlaEscalationRule rule : definition.getEscalationRules()) {
            if (!Boolean.TRUE.equals(rule.getIsActive())) {
                continue;
            }
            
            // Check if this escalation level should trigger
            if (elapsedMinutes >= rule.getTriggerTimeMinutes() && 
                tracking.getCurrentEscalationLevel() < rule.getEscalationLevel()) {
                
                // Check if deadline is breached
                boolean shouldEscalate = false;
                
                if (tracking.getFirstResponseDeadline() != null && 
                    now.isAfter(tracking.getFirstResponseDeadline()) &&
                    (tracking.getFirstResponseStatus() == null || "Pending".equals(tracking.getFirstResponseStatus()))) {
                    shouldEscalate = true;
                } else if (tracking.getResolutionDeadline() != null && 
                          now.isAfter(tracking.getResolutionDeadline()) &&
                          (tracking.getResolutionStatus() == null || "Pending".equals(tracking.getResolutionStatus()))) {
                    shouldEscalate = true;
                }
                
                if (shouldEscalate) {
                    escalate(tracking, rule, now);
                }
            }
        }
    }
    
    private void escalate(SlaTracking tracking, SlaEscalationRule rule, LocalDateTime escalationTime) {
        // Update tracking
        tracking.setCurrentEscalationLevel(rule.getEscalationLevel());
        tracking.setLastEscalationTime(escalationTime);
        tracking.setIsBreached(true);
        if (tracking.getBreachTime() == null) {
            tracking.setBreachTime(escalationTime);
        }
        slaTrackingRepository.save(tracking);
        
        // Create escalation history
        SlaEscalationHistory history = new SlaEscalationHistory();
        history.setEntityId(tracking.getEntityId());
        history.setEscalationRule(rule);
        history.setEscalationLevel(rule.getEscalationLevel());
        history.setEscalationType(rule.getEscalationType());
        history.setEscalatedToUserId(rule.getEscalateToUserId());
        history.setEscalatedToRole(rule.getEscalateToRole());
        history.setEscalationReason("SLA deadline breached - " + rule.getEscalationType() + " escalation");
        history.setEscalationTime(escalationTime);
        escalationHistoryRepository.save(history);
        
        // Trigger escalation action based on type
        performEscalationAction(tracking, rule);
    }
    
    private void performEscalationAction(SlaTracking tracking, SlaEscalationRule rule) {
        // This would integrate with notification service, user service, etc.
        // For now, this is a placeholder
        
        switch (rule.getEscalationType()) {
            case "Email":
                // Send email notification
                break;
            case "Notification":
                // Send in-app notification
                break;
            case "Assign":
                // Reassign case to different user
                if (rule.getEscalateToUserId() != null) {
                    // Update case assignment via case service
                }
                break;
            case "Escalate":
                // Escalate to manager or role
                if (rule.getEscalateToRole() != null) {
                    // Find users with role and assign
                }
                break;
        }
    }
    
    public List<SlaEscalationHistory> getEscalationHistory(UUID entityId) {
        return escalationHistoryRepository.findByEntityIdOrderByEscalationTimeDesc(entityId);
    }
}

