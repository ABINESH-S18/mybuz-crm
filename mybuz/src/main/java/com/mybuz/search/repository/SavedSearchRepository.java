package com.mybuz.search.repository;

import com.mybuz.search.model.SavedSearch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SavedSearchRepository extends JpaRepository<SavedSearch, UUID> {
    
    List<SavedSearch> findByUserIdAndEntityTypeOrderByIsDefaultDescCreatedAtDesc(String userId, String entityType);
    
    List<SavedSearch> findByEntityTypeAndIsSharedTrueOrderByCreatedAtDesc(String entityType);
    
    List<SavedSearch> findByUserIdOrderByCreatedAtDesc(String userId);
    
    Optional<SavedSearch> findByUserIdAndEntityTypeAndIsDefaultTrue(String userId, String entityType);
    
    boolean existsByUserIdAndEntityTypeAndSearchName(String userId, String entityType, String searchName);
}

