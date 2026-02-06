package com.mybuz.audit.service;

import com.mybuz.audit.dto.AuditLogDTO;
import com.mybuz.audit.model.AuditLog;
import com.mybuz.audit.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class AuditService {
    
    @Autowired
    private AuditLogRepository auditLogRepository;
    
    public AuditLogDTO createAuditLog(AuditLogDTO auditLogDTO) {
        AuditLog auditLog = convertToEntity(auditLogDTO);
        auditLog = auditLogRepository.save(auditLog);
        return convertToDTO(auditLog);
    }
    
    public Page<AuditLogDTO> findAll(Pageable pageable) {
        return auditLogRepository.findAll(pageable)
                .map(this::convertToDTO);
    }
    
    public Page<AuditLogDTO> findByEntityType(String entityType, Pageable pageable) {
        return auditLogRepository.findByEntityType(entityType, pageable)
                .map(this::convertToDTO);
    }
    
    public Page<AuditLogDTO> findByEntity(String entityType, String entityId, Pageable pageable) {
        return auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId, pageable)
                .map(this::convertToDTO);
    }
    
    public Page<AuditLogDTO> findByUserId(UUID userId, Pageable pageable) {
        return auditLogRepository.findByUserId(userId, pageable)
                .map(this::convertToDTO);
    }
    
    public Page<AuditLogDTO> findByAction(String action, Pageable pageable) {
        return auditLogRepository.findByAction(action, pageable)
                .map(this::convertToDTO);
    }
    
    public Page<AuditLogDTO> findByStatus(String status, Pageable pageable) {
        return auditLogRepository.findByStatus(status, pageable)
                .map(this::convertToDTO);
    }
    
    public Page<AuditLogDTO> findByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        return auditLogRepository.findByDateRange(startDate, endDate, pageable)
                .map(this::convertToDTO);
    }
    
    public Page<AuditLogDTO> findByFilters(String entityType, String entityId, UUID userId, 
                                           String action, String status, 
                                           LocalDateTime startDate, LocalDateTime endDate, 
                                           Pageable pageable) {
        return auditLogRepository.findByFilters(entityType, entityId, userId, action, status, 
                                                startDate, endDate, pageable)
                .map(this::convertToDTO);
    }
    
    public List<String> getEntityTypes() {
        return auditLogRepository.findDistinctEntityTypes();
    }
    
    public List<String> getActions() {
        return auditLogRepository.findDistinctActions();
    }
    
    public Long countByEntity(String entityType, String entityId) {
        return auditLogRepository.countByEntity(entityType, entityId);
    }
    
    private AuditLogDTO convertToDTO(AuditLog auditLog) {
        AuditLogDTO dto = new AuditLogDTO();
        dto.setId(auditLog.getId().toString());
        dto.setEntityType(auditLog.getEntityType());
        dto.setEntityId(auditLog.getEntityId());
        dto.setAction(auditLog.getAction());
        dto.setUserId(auditLog.getUserId() != null ? auditLog.getUserId().toString() : null);
        dto.setUsername(auditLog.getUsername());
        dto.setIpAddress(auditLog.getIpAddress());
        dto.setUserAgent(auditLog.getUserAgent());
        dto.setOldValues(auditLog.getOldValues());
        dto.setNewValues(auditLog.getNewValues());
        dto.setChangedFields(auditLog.getChangedFields());
        dto.setDescription(auditLog.getDescription());
        dto.setServiceName(auditLog.getServiceName());
        dto.setRequestId(auditLog.getRequestId());
        dto.setStatus(auditLog.getStatus());
        dto.setErrorMessage(auditLog.getErrorMessage());
        dto.setDurationMs(auditLog.getDurationMs());
        dto.setCreatedAt(auditLog.getCreatedAt());
        return dto;
    }
    
    private AuditLog convertToEntity(AuditLogDTO dto) {
        AuditLog auditLog = new AuditLog();
        auditLog.setEntityType(dto.getEntityType());
        auditLog.setEntityId(dto.getEntityId());
        auditLog.setAction(dto.getAction());
        auditLog.setUserId(dto.getUserId() != null ? UUID.fromString(dto.getUserId()) : null);
        auditLog.setUsername(dto.getUsername());
        auditLog.setIpAddress(dto.getIpAddress());
        auditLog.setUserAgent(dto.getUserAgent());
        auditLog.setOldValues(dto.getOldValues());
        auditLog.setNewValues(dto.getNewValues());
        auditLog.setChangedFields(dto.getChangedFields());
        auditLog.setDescription(dto.getDescription());
        auditLog.setServiceName(dto.getServiceName());
        auditLog.setRequestId(dto.getRequestId());
        auditLog.setStatus(dto.getStatus());
        auditLog.setErrorMessage(dto.getErrorMessage());
        auditLog.setDurationMs(dto.getDurationMs());
        return auditLog;
    }
}

