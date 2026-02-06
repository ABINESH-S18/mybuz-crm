package com.mybuz.territory.service;

import com.mybuz.territory.dto.TerritoryAssignmentDTO;
import com.mybuz.territory.dto.TerritoryDTO;
import com.mybuz.territory.model.Territory;
import com.mybuz.territory.model.TerritoryAssignment;
import com.mybuz.territory.repository.TerritoryAssignmentRepository;
import com.mybuz.territory.repository.TerritoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class TerritoryService {
    
    @Autowired
    private TerritoryRepository territoryRepository;
    
    @Autowired
    private TerritoryAssignmentRepository assignmentRepository;
    
    public List<TerritoryDTO> findAll() {
        return territoryRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<TerritoryDTO> findById(UUID id) {
        return territoryRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }
    
    public List<TerritoryDTO> findByStatus(String status) {
        return territoryRepository.findByStatusAndDeletedAtIsNull(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<TerritoryDTO> findByUser(UUID userId) {
        return territoryRepository.findActiveTerritoriesByUser(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<TerritoryDTO> findByType(String territoryType) {
        return territoryRepository.findByTerritoryTypeAndDeletedAtIsNull(territoryType).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<TerritoryDTO> findByLocation(String country, String state, String city) {
        return territoryRepository.findTerritoriesByLocation(country, state, city).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<TerritoryDTO> findChildren(UUID parentTerritoryId) {
        return territoryRepository.findByParentTerritoryIdAndDeletedAtIsNull(parentTerritoryId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public TerritoryDTO create(TerritoryDTO territoryDTO) {
        Territory territory = convertToEntity(territoryDTO);
        territory = territoryRepository.save(territory);
        return convertToDTO(territory);
    }
    
    public Optional<TerritoryDTO> update(UUID id, TerritoryDTO territoryDTO) {
        return territoryRepository.findByIdAndDeletedAtIsNull(id).map(territory -> {
            updateEntityFromDTO(territory, territoryDTO);
            territory = territoryRepository.save(territory);
            return convertToDTO(territory);
        });
    }
    
    public boolean delete(UUID id) {
        return territoryRepository.findByIdAndDeletedAtIsNull(id).map(territory -> {
            territory.setDeletedAt(LocalDateTime.now());
            territoryRepository.save(territory);
            return true;
        }).orElse(false);
    }
    
    public TerritoryAssignmentDTO assignUser(UUID territoryId, TerritoryAssignmentDTO assignmentDTO) {
        Territory territory = territoryRepository.findByIdAndDeletedAtIsNull(territoryId)
                .orElseThrow(() -> new RuntimeException("Territory not found"));
        
        TerritoryAssignment assignment = convertAssignmentToEntity(assignmentDTO);
        assignment.setTerritory(territory);
        
        if (territory.getAssignments() == null) {
            territory.setAssignments(new ArrayList<>());
        }
        
        assignment = assignmentRepository.save(assignment);
        return convertAssignmentToDTO(assignment);
    }
    
    public Optional<TerritoryAssignmentDTO> updateAssignment(UUID assignmentId, TerritoryAssignmentDTO assignmentDTO) {
        return assignmentRepository.findById(assignmentId).map(assignment -> {
            updateAssignmentFromDTO(assignment, assignmentDTO);
            assignment = assignmentRepository.save(assignment);
            return convertAssignmentToDTO(assignment);
        });
    }
    
    public boolean removeAssignment(UUID assignmentId) {
        return assignmentRepository.findById(assignmentId).map(assignment -> {
            assignmentRepository.delete(assignment);
            return true;
        }).orElse(false);
    }
    
    public List<TerritoryAssignmentDTO> getTerritoryAssignments(UUID territoryId) {
        return assignmentRepository.findActiveAssignmentsByTerritory(territoryId, LocalDate.now()).stream()
                .map(this::convertAssignmentToDTO)
                .collect(Collectors.toList());
    }
    
    public List<TerritoryAssignmentDTO> getUserAssignments(UUID userId) {
        return assignmentRepository.findActiveAssignmentsByUser(userId, LocalDate.now()).stream()
                .map(this::convertAssignmentToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<UUID> findTerritoryForAccount(UUID accountId, String country, String state, String city, String industry) {
        // First try location-based matching
        if (country != null) {
            List<Territory> territories = territoryRepository.findTerritoriesByLocation(country, state, city);
            if (!territories.isEmpty()) {
                return Optional.of(territories.get(0).getId());
            }
        }
        
        // Then try industry-based
        if (industry != null) {
            List<Territory> territories = territoryRepository.findByIndustryAndDeletedAtIsNull(industry);
            if (!territories.isEmpty()) {
                return Optional.of(territories.get(0).getId());
            }
        }
        
        return Optional.empty();
    }
    
    private TerritoryDTO convertToDTO(Territory territory) {
        TerritoryDTO dto = new TerritoryDTO();
        dto.setId(territory.getId().toString());
        dto.setName(territory.getName());
        dto.setDescription(territory.getDescription());
        dto.setTerritoryType(territory.getTerritoryType());
        dto.setParentTerritoryId(territory.getParentTerritoryId() != null ? territory.getParentTerritoryId().toString() : null);
        dto.setStatus(territory.getStatus());
        dto.setRegion(territory.getRegion());
        dto.setCountry(territory.getCountry());
        dto.setState(territory.getState());
        dto.setCity(territory.getCity());
        dto.setPostalCode(territory.getPostalCode());
        dto.setIndustry(territory.getIndustry());
        dto.setQuota(territory.getQuota());
        dto.setAssignedUserId(territory.getAssignedUserId() != null ? territory.getAssignedUserId().toString() : null);
        dto.setCreatedAt(territory.getCreatedAt());
        dto.setUpdatedAt(territory.getUpdatedAt());
        
        if (territory.getAssignments() != null) {
            dto.setAssignments(territory.getAssignments().stream()
                    .map(this::convertAssignmentToDTO)
                    .collect(Collectors.toList()));
        }
        
        return dto;
    }
    
    private Territory convertToEntity(TerritoryDTO dto) {
        Territory territory = new Territory();
        updateEntityFromDTO(territory, dto);
        return territory;
    }
    
    private void updateEntityFromDTO(Territory territory, TerritoryDTO dto) {
        if (dto.getName() != null) territory.setName(dto.getName());
        if (dto.getDescription() != null) territory.setDescription(dto.getDescription());
        if (dto.getTerritoryType() != null) territory.setTerritoryType(dto.getTerritoryType());
        if (dto.getParentTerritoryId() != null) territory.setParentTerritoryId(UUID.fromString(dto.getParentTerritoryId()));
        if (dto.getStatus() != null) territory.setStatus(dto.getStatus());
        if (dto.getRegion() != null) territory.setRegion(dto.getRegion());
        if (dto.getCountry() != null) territory.setCountry(dto.getCountry());
        if (dto.getState() != null) territory.setState(dto.getState());
        if (dto.getCity() != null) territory.setCity(dto.getCity());
        if (dto.getPostalCode() != null) territory.setPostalCode(dto.getPostalCode());
        if (dto.getIndustry() != null) territory.setIndustry(dto.getIndustry());
        if (dto.getQuota() != null) territory.setQuota(dto.getQuota());
        if (dto.getAssignedUserId() != null) territory.setAssignedUserId(UUID.fromString(dto.getAssignedUserId()));
    }
    
    private TerritoryAssignmentDTO convertAssignmentToDTO(TerritoryAssignment assignment) {
        TerritoryAssignmentDTO dto = new TerritoryAssignmentDTO();
        dto.setId(assignment.getId().toString());
        dto.setTerritoryId(assignment.getTerritory().getId().toString());
        dto.setUserId(assignment.getUserId().toString());
        dto.setRole(assignment.getRole());
        dto.setAssignmentType(assignment.getAssignmentType());
        dto.setStartDate(assignment.getStartDate());
        dto.setEndDate(assignment.getEndDate());
        dto.setIsActive(assignment.getIsActive());
        dto.setCreatedAt(assignment.getCreatedAt());
        dto.setUpdatedAt(assignment.getUpdatedAt());
        return dto;
    }
    
    private TerritoryAssignment convertAssignmentToEntity(TerritoryAssignmentDTO dto) {
        TerritoryAssignment assignment = new TerritoryAssignment();
        updateAssignmentFromDTO(assignment, dto);
        return assignment;
    }
    
    private void updateAssignmentFromDTO(TerritoryAssignment assignment, TerritoryAssignmentDTO dto) {
        if (dto.getUserId() != null) assignment.setUserId(UUID.fromString(dto.getUserId()));
        if (dto.getRole() != null) assignment.setRole(dto.getRole());
        if (dto.getAssignmentType() != null) assignment.setAssignmentType(dto.getAssignmentType());
        if (dto.getStartDate() != null) assignment.setStartDate(dto.getStartDate());
        if (dto.getEndDate() != null) assignment.setEndDate(dto.getEndDate());
        if (dto.getIsActive() != null) assignment.setIsActive(dto.getIsActive());
    }
}

