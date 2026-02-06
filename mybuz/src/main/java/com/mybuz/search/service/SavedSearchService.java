package com.mybuz.search.service;

import com.mybuz.search.dto.SavedSearchDTO;
import com.mybuz.search.model.SavedSearch;
import com.mybuz.search.repository.SavedSearchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class SavedSearchService {
    
    @Autowired
    private SavedSearchRepository savedSearchRepository;
    
    public List<SavedSearchDTO> getSavedSearchesByUser(String userId, String entityType) {
        return savedSearchRepository.findByUserIdAndEntityTypeOrderByIsDefaultDescCreatedAtDesc(userId, entityType)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<SavedSearchDTO> getSharedSearches(String entityType) {
        return savedSearchRepository.findByEntityTypeAndIsSharedTrueOrderByCreatedAtDesc(entityType)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<SavedSearchDTO> getSavedSearchById(UUID id) {
        return savedSearchRepository.findById(id)
                .map(this::toDTO);
    }
    
    public SavedSearchDTO createSavedSearch(SavedSearchDTO dto) {
        // Check if name already exists for this user and entity type
        if (dto.getUserId() != null && 
            savedSearchRepository.existsByUserIdAndEntityTypeAndSearchName(
                dto.getUserId(), dto.getEntityType(), dto.getSearchName())) {
            throw new IllegalArgumentException("Search name already exists");
        }
        
        // If this is set as default, unset other defaults
        if (dto.getIsDefault() != null && dto.getIsDefault() && dto.getUserId() != null) {
            savedSearchRepository.findByUserIdAndEntityTypeAndIsDefaultTrue(dto.getUserId(), dto.getEntityType())
                    .ifPresent(existing -> {
                        existing.setIsDefault(false);
                        savedSearchRepository.save(existing);
                    });
        }
        
        SavedSearch search = toEntity(dto);
        search = savedSearchRepository.save(search);
        return toDTO(search);
    }
    
    public Optional<SavedSearchDTO> updateSavedSearch(UUID id, SavedSearchDTO dto) {
        return savedSearchRepository.findById(id).map(existing -> {

            // Check if name is being changed and if it conflicts
            if (!existing.getSearchName().equals(dto.getSearchName()) &&
                    dto.getUserId() != null) {

                if (savedSearchRepository.existsByUserIdAndEntityTypeAndSearchName(
                        dto.getUserId(), dto.getEntityType(), dto.getSearchName())) {
                    throw new IllegalArgumentException("Search name already exists");
                }
            }

            existing.setSearchName(dto.getSearchName());
            existing.setFilterCriteria(dto.getFilterCriteria());
            existing.setIsShared(dto.getIsShared());
            existing.setIsDefault(dto.getIsDefault());
            existing.setDescription(dto.getDescription());

            // If this is set as default, unset other defaults
            if (Boolean.TRUE.equals(dto.getIsDefault()) && existing.getUserId() != null) {
                savedSearchRepository
                        .findByUserIdAndEntityTypeAndIsDefaultTrue(
                                existing.getUserId(),
                                existing.getEntityType()
                        )
                        .ifPresent(otherDefault -> {
                            if (!otherDefault.getId().equals(existing.getId())) {
                                otherDefault.setIsDefault(false);
                                savedSearchRepository.save(otherDefault);
                            }
                        });
            }

            savedSearchRepository.save(existing);
            return toDTO(existing);
        });
    }

    
    public void deleteSavedSearch(UUID id) {
        savedSearchRepository.deleteById(id);
    }
    
    private SavedSearchDTO toDTO(SavedSearch search) {
        SavedSearchDTO dto = new SavedSearchDTO();
        dto.setId(search.getId());
        dto.setSearchName(search.getSearchName());
        dto.setEntityType(search.getEntityType());
        dto.setFilterCriteria(search.getFilterCriteria());
        dto.setUserId(search.getUserId());
        dto.setIsShared(search.getIsShared());
        dto.setIsDefault(search.getIsDefault());
        dto.setDescription(search.getDescription());
        dto.setCreatedAt(search.getCreatedAt());
        dto.setUpdatedAt(search.getUpdatedAt());
        return dto;
    }
    
    private SavedSearch toEntity(SavedSearchDTO dto) {
        SavedSearch search = new SavedSearch();
        search.setSearchName(dto.getSearchName());
        search.setEntityType(dto.getEntityType());
        search.setFilterCriteria(dto.getFilterCriteria());
        search.setUserId(dto.getUserId());
        search.setIsShared(dto.getIsShared());
        search.setIsDefault(dto.getIsDefault());
        search.setDescription(dto.getDescription());
        return search;
    }
}

