package com.mybuz.search.controller;

import com.mybuz.search.dto.AdvancedSearchRequest;
import com.mybuz.search.dto.SavedSearchDTO;
import com.mybuz.search.service.SavedSearchService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/advanced-search")
//@CrossOrigin(origins = "*")
public class AdvancedSearchController {
    
    @Autowired
    private SavedSearchService savedSearchService;
    
    // Note: Actual search execution would be handled by individual entity services
    // This service manages saved searches and filter criteria
    
    @GetMapping("/saved/user/{userId}/entity/{entityType}")
    public ResponseEntity<List<SavedSearchDTO>> getSavedSearches(
            @PathVariable String userId,
            @PathVariable String entityType) {
        return ResponseEntity.ok(savedSearchService.getSavedSearchesByUser(userId, entityType));
    }
    
    @GetMapping("/saved/shared/entity/{entityType}")
    public ResponseEntity<List<SavedSearchDTO>> getSharedSearches(@PathVariable String entityType) {
        return ResponseEntity.ok(savedSearchService.getSharedSearches(entityType));
    }
    
    @GetMapping("/saved/{id}")
    public ResponseEntity<SavedSearchDTO> getSavedSearchById(@PathVariable UUID id) {
        return savedSearchService.getSavedSearchById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/saved")
    public ResponseEntity<SavedSearchDTO> createSavedSearch(@Valid @RequestBody SavedSearchDTO dto) {
        try {
            SavedSearchDTO created = savedSearchService.createSavedSearch(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PutMapping("/saved/{id}")
    public ResponseEntity<SavedSearchDTO> updateSavedSearch(@PathVariable UUID id,
                                                            @Valid @RequestBody SavedSearchDTO dto) {
        try {
            return savedSearchService.updateSavedSearch(id, dto)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @DeleteMapping("/saved/{id}")
    public ResponseEntity<Void> deleteSavedSearch(@PathVariable UUID id) {
        savedSearchService.deleteSavedSearch(id);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/validate")
    public ResponseEntity<Object> validateSearchRequest(@Valid @RequestBody AdvancedSearchRequest request) {
        // Validate the search request structure
        // Actual search execution is handled by entity services
        return ResponseEntity.ok().build();
    }
}

