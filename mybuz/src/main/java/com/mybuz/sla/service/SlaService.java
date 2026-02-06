package com.mybuz.sla.service;

import com.mybuz.sla.dto.SlaDefinitionDTO;
import com.mybuz.sla.dto.SlaTrackingDTO;
import com.mybuz.sla.model.SlaDefinition;
import com.mybuz.sla.model.SlaEscalationRule;
import com.mybuz.sla.model.SlaTracking;
import com.mybuz.sla.repository.SlaDefinitionRepository;
import com.mybuz.sla.repository.SlaTrackingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class SlaService {
    
    @Autowired
    private SlaDefinitionRepository slaDefinitionRepository;
    
    @Autowired
    private SlaTrackingRepository slaTrackingRepository;
    
    @Autowired
    private SlaEscalationService escalationService;
    
    public List<SlaDefinitionDTO> findAllSlaDefinitions() {
        return slaDefinitionRepository.findByDeletedAtIsNull().stream()
                .map(this::convertDefinitionToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<SlaDefinitionDTO> findSlaDefinitionById(UUID id) {
        return slaDefinitionRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertDefinitionToDTO);
    }
    
    public SlaDefinitionDTO createSlaDefinition(SlaDefinitionDTO dto) {
        SlaDefinition definition = convertDefinitionToEntity(dto);
        definition = slaDefinitionRepository.save(definition);
        return convertDefinitionToDTO(definition);
    }
    
    public Optional<SlaDefinitionDTO> updateSlaDefinition(UUID id, SlaDefinitionDTO dto) {
        return slaDefinitionRepository.findByIdAndDeletedAtIsNull(id).map(definition -> {
            updateDefinitionFromDTO(definition, dto);
            definition = slaDefinitionRepository.save(definition);
            return convertDefinitionToDTO(definition);
        });
    }
    
    public Optional<SlaDefinitionDTO> findMatchingSla(String entityType, String priority, String caseType) {
        List<SlaDefinition> matching = slaDefinitionRepository.findMatchingSla(entityType, priority, caseType);
        return matching.stream().findFirst().map(this::convertDefinitionToDTO);
    }
    
    public SlaTrackingDTO initializeSlaTracking(UUID entityId, String entityType, String priority, String caseType) {
        // Find matching SLA definition
        Optional<SlaDefinitionDTO> slaDef = findMatchingSla(entityType, priority, caseType);
        
        if (slaDef.isEmpty()) {
            throw new RuntimeException("No matching SLA definition found");
        }
        
        SlaDefinition definition = slaDefinitionRepository.findById(UUID.fromString(slaDef.get().getId()))
                .orElseThrow();
        
        // Create SLA tracking
        SlaTracking tracking = new SlaTracking();
        tracking.setEntityId(entityId);
        tracking.setEntityType(entityType);
        tracking.setSlaDefinition(definition);
        
        LocalDateTime now = LocalDateTime.now();
        
        // Calculate deadlines
        if (definition.getFirstResponseTimeMinutes() != null) {
            tracking.setFirstResponseDeadline(now.plusMinutes(definition.getFirstResponseTimeMinutes()));
            tracking.setFirstResponseStatus("Pending");
        }
        
        if (definition.getResolutionTimeMinutes() != null) {
            tracking.setResolutionDeadline(now.plusMinutes(definition.getResolutionTimeMinutes()));
            tracking.setResolutionStatus("Pending");
        }
        
        tracking = slaTrackingRepository.save(tracking);
        return convertTrackingToDTO(tracking);
    }
    
    public Optional<SlaTrackingDTO> getSlaTracking(UUID entityId, String entityType) {
        return slaTrackingRepository.findByEntityIdAndEntityType(entityId, entityType)
                .map(this::convertTrackingToDTO);
    }
    
    public void updateFirstResponse(UUID entityId, String entityType, LocalDateTime responseTime) {
        slaTrackingRepository.findByEntityIdAndEntityType(entityId, entityType).ifPresent(tracking -> {
            tracking.setFirstResponseActual(responseTime);
            
            if (tracking.getFirstResponseDeadline() != null) {
                if (responseTime.isBefore(tracking.getFirstResponseDeadline()) || 
                    responseTime.isEqual(tracking.getFirstResponseDeadline())) {
                    tracking.setFirstResponseStatus("OnTime");
                } else {
                    tracking.setFirstResponseStatus("Overdue");
                    Duration breach = Duration.between(tracking.getFirstResponseDeadline(), responseTime);
                    tracking.setFirstResponseBreachMinutes((int) breach.toMinutes());
                    tracking.setIsBreached(true);
                    if (tracking.getBreachTime() == null) {
                        tracking.setBreachTime(tracking.getFirstResponseDeadline());
                    }
                }
            }
            
            slaTrackingRepository.save(tracking);
        });
    }
    
    public void updateResolution(UUID entityId, String entityType, LocalDateTime resolutionTime) {
        slaTrackingRepository.findByEntityIdAndEntityType(entityId, entityType).ifPresent(tracking -> {
            tracking.setResolutionActual(resolutionTime);
            
            if (tracking.getResolutionDeadline() != null) {
                if (resolutionTime.isBefore(tracking.getResolutionDeadline()) || 
                    resolutionTime.isEqual(tracking.getResolutionDeadline())) {
                    tracking.setResolutionStatus("OnTime");
                } else {
                    tracking.setResolutionStatus("Overdue");
                    Duration breach = Duration.between(tracking.getResolutionDeadline(), resolutionTime);
                    tracking.setResolutionBreachMinutes((int) breach.toMinutes());
                    tracking.setIsBreached(true);
                    if (tracking.getBreachTime() == null) {
                        tracking.setBreachTime(tracking.getResolutionDeadline());
                    }
                }
            }
            
            slaTrackingRepository.save(tracking);
        });
    }
    
    public List<SlaTrackingDTO> findBreachedSlas(String entityType) {
        return slaTrackingRepository.findBreachedSlas(entityType).stream()
                .map(this::convertTrackingToDTO)
                .collect(Collectors.toList());
    }
    
    public List<SlaTrackingDTO> findOverdueFirstResponse(String entityType) {
        return slaTrackingRepository.findOverdueFirstResponse(LocalDateTime.now(), entityType).stream()
                .map(this::convertTrackingToDTO)
                .collect(Collectors.toList());
    }
    
    public List<SlaTrackingDTO> findOverdueResolution(String entityType) {
        return slaTrackingRepository.findOverdueResolution(LocalDateTime.now(), entityType).stream()
                .map(this::convertTrackingToDTO)
                .collect(Collectors.toList());
    }
    
    private SlaDefinitionDTO convertDefinitionToDTO(SlaDefinition definition) {
        SlaDefinitionDTO dto = new SlaDefinitionDTO();
        dto.setId(definition.getId().toString());
        dto.setName(definition.getName());
        dto.setDescription(definition.getDescription());
        dto.setEntityType(definition.getEntityType());
        dto.setPriority(definition.getPriority());
        dto.setCaseType(definition.getCaseType());
        dto.setFirstResponseTimeMinutes(definition.getFirstResponseTimeMinutes());
        dto.setResolutionTimeMinutes(definition.getResolutionTimeMinutes());
        dto.setBusinessHoursOnly(definition.getBusinessHoursOnly());
        dto.setTimezone(definition.getTimezone());
        dto.setIsActive(definition.getIsActive());
        dto.setCreatedAt(definition.getCreatedAt());
        dto.setUpdatedAt(definition.getUpdatedAt());
        return dto;
    }
    
    private SlaDefinition convertDefinitionToEntity(SlaDefinitionDTO dto) {
        SlaDefinition definition = new SlaDefinition();
        updateDefinitionFromDTO(definition, dto);
        return definition;
    }
    
    private void updateDefinitionFromDTO(SlaDefinition definition, SlaDefinitionDTO dto) {
        if (dto.getName() != null) definition.setName(dto.getName());
        if (dto.getDescription() != null) definition.setDescription(dto.getDescription());
        if (dto.getEntityType() != null) definition.setEntityType(dto.getEntityType());
        if (dto.getPriority() != null) definition.setPriority(dto.getPriority());
        if (dto.getCaseType() != null) definition.setCaseType(dto.getCaseType());
        if (dto.getFirstResponseTimeMinutes() != null) definition.setFirstResponseTimeMinutes(dto.getFirstResponseTimeMinutes());
        if (dto.getResolutionTimeMinutes() != null) definition.setResolutionTimeMinutes(dto.getResolutionTimeMinutes());
        if (dto.getBusinessHoursOnly() != null) definition.setBusinessHoursOnly(dto.getBusinessHoursOnly());
        if (dto.getTimezone() != null) definition.setTimezone(dto.getTimezone());
        if (dto.getIsActive() != null) definition.setIsActive(dto.getIsActive());
    }
    
    private SlaTrackingDTO convertTrackingToDTO(SlaTracking tracking) {
        SlaTrackingDTO dto = new SlaTrackingDTO();
        dto.setId(tracking.getId().toString());
        dto.setEntityId(tracking.getEntityId().toString());
        dto.setEntityType(tracking.getEntityType());
        dto.setSlaDefinitionId(tracking.getSlaDefinition() != null ? tracking.getSlaDefinition().getId().toString() : null);
        dto.setFirstResponseDeadline(tracking.getFirstResponseDeadline());
        dto.setFirstResponseActual(tracking.getFirstResponseActual());
        dto.setFirstResponseStatus(tracking.getFirstResponseStatus());
        dto.setFirstResponseBreachMinutes(tracking.getFirstResponseBreachMinutes());
        dto.setResolutionDeadline(tracking.getResolutionDeadline());
        dto.setResolutionActual(tracking.getResolutionActual());
        dto.setResolutionStatus(tracking.getResolutionStatus());
        dto.setResolutionBreachMinutes(tracking.getResolutionBreachMinutes());
        dto.setCurrentEscalationLevel(tracking.getCurrentEscalationLevel());
        dto.setLastEscalationTime(tracking.getLastEscalationTime());
        dto.setIsBreached(tracking.getIsBreached());
        dto.setBreachTime(tracking.getBreachTime());
        dto.setCreatedAt(tracking.getCreatedAt());
        dto.setUpdatedAt(tracking.getUpdatedAt());
        return dto;
    }
}

