package com.mybuz.cases.service;

import com.mybuz.cases.dto.CaseDTO;
import com.mybuz.cases.model.Case;
import com.mybuz.cases.repository.CaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class CaseService {

    @Autowired
    private CaseRepository caseRepository;

    public List<CaseDTO> findAll() {
        return caseRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<CaseDTO> findById(UUID id) {
        return caseRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }

    public Optional<CaseDTO> findByCaseNumber(String caseNumber) {
        return caseRepository.findByCaseNumberAndDeletedAtIsNull(caseNumber)
                .map(this::convertToDTO);
    }

    public List<CaseDTO> search(String searchTerm) {
        return caseRepository.searchCases(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<CaseDTO> findByStatus(String status) {
        return caseRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<CaseDTO> findByPriority(String priority) {
        return caseRepository.findByPriority(priority).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<CaseDTO> findByType(String type) {
        return caseRepository.findByType(type).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<CaseDTO> findByAccountId(UUID accountId) {
        return caseRepository.findByAccountIdAndDeletedAtIsNull(accountId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<CaseDTO> findByContactId(UUID contactId) {
        return caseRepository.findByContactIdAndDeletedAtIsNull(contactId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<CaseDTO> findByAssignedUser(UUID userId) {
        return caseRepository.findByAssignedUserIdAndDeletedAtIsNull(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CaseDTO create(CaseDTO caseDTO) {
        Case caseEntity = convertToEntity(caseDTO);
        caseEntity = caseRepository.save(caseEntity);
        return convertToDTO(caseEntity);
    }

    public Optional<CaseDTO> update(UUID id, CaseDTO caseDTO) {
        return caseRepository.findByIdAndDeletedAtIsNull(id).map(caseEntity -> {
            updateEntityFromDTO(caseEntity, caseDTO);
            caseEntity = caseRepository.save(caseEntity);
            return convertToDTO(caseEntity);
        });
    }

    public boolean delete(UUID id) {
        return caseRepository.findByIdAndDeletedAtIsNull(id).map(caseEntity -> {
            caseEntity.setDeletedAt(LocalDateTime.now());
            caseRepository.save(caseEntity);
            return true;
        }).orElse(false);
    }

    private CaseDTO convertToDTO(Case caseEntity) {
        CaseDTO dto = new CaseDTO();
        dto.setId(caseEntity.getId().toString());
        dto.setCaseNumber(caseEntity.getCaseNumber());
        dto.setSubject(caseEntity.getSubject());
        dto.setDescription(caseEntity.getDescription());
        dto.setStatus(caseEntity.getStatus());
        dto.setPriority(caseEntity.getPriority());
        dto.setType(caseEntity.getType());
        dto.setAccountId(caseEntity.getAccountId() != null ? caseEntity.getAccountId().toString() : null);
        dto.setContactId(caseEntity.getContactId() != null ? caseEntity.getContactId().toString() : null);
        dto.setAssignedUserId(
                caseEntity.getAssignedUserId() != null ? caseEntity.getAssignedUserId().toString() : null);
        dto.setResolution(caseEntity.getResolution());
        dto.setWorkLog(caseEntity.getWorkLog());
        dto.setFirstResponseDate(caseEntity.getFirstResponseDate());
        dto.setResolvedDate(caseEntity.getResolvedDate());
        dto.setClosedDate(caseEntity.getClosedDate());
        dto.setCreatedAt(caseEntity.getCreatedAt());
        dto.setUpdatedAt(caseEntity.getUpdatedAt());
        return dto;
    }

    private Case convertToEntity(CaseDTO dto) {
        Case caseEntity = new Case();
        updateEntityFromDTO(caseEntity, dto);
        return caseEntity;
    }

    private void updateEntityFromDTO(Case caseEntity, CaseDTO dto) {
        if (dto.getSubject() != null)
            caseEntity.setSubject(dto.getSubject());
        if (dto.getDescription() != null)
            caseEntity.setDescription(dto.getDescription());
        if (dto.getStatus() != null)
            caseEntity.setStatus(dto.getStatus());
        if (dto.getPriority() != null)
            caseEntity.setPriority(dto.getPriority());
        if (dto.getType() != null)
            caseEntity.setType(dto.getType());
        if (dto.getAccountId() != null)
            caseEntity.setAccountId(UUID.fromString(dto.getAccountId()));
        if (dto.getContactId() != null)
            caseEntity.setContactId(UUID.fromString(dto.getContactId()));
        if (dto.getAssignedUserId() != null)
            caseEntity.setAssignedUserId(UUID.fromString(dto.getAssignedUserId()));
        if (dto.getResolution() != null)
            caseEntity.setResolution(dto.getResolution());
        if (dto.getWorkLog() != null)
            caseEntity.setWorkLog(dto.getWorkLog());
    }
}
