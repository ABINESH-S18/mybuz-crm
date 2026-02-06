package com.mybuz.territory.repository;

import com.mybuz.territory.model.Territory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TerritoryRepository extends JpaRepository<Territory, UUID> {
    
    Optional<Territory> findByIdAndDeletedAtIsNull(UUID id);
    
    List<Territory> findByDeletedAtIsNull();
    
    List<Territory> findByStatusAndDeletedAtIsNull(String status);
    
    List<Territory> findByParentTerritoryIdAndDeletedAtIsNull(UUID parentTerritoryId);
    
    List<Territory> findByAssignedUserIdAndDeletedAtIsNull(UUID assignedUserId);
    
    List<Territory> findByTerritoryTypeAndDeletedAtIsNull(String territoryType);
    
    List<Territory> findByRegionAndDeletedAtIsNull(String region);
    
    List<Territory> findByCountryAndDeletedAtIsNull(String country);
    
    List<Territory> findByIndustryAndDeletedAtIsNull(String industry);
    
    @Query("SELECT t FROM Territory t WHERE t.assignedUserId = :userId " +
           "AND t.status = 'Active' AND t.deletedAt IS NULL")
    List<Territory> findActiveTerritoriesByUser(@Param("userId") UUID userId);
    
    @Query("SELECT t FROM Territory t WHERE t.country = :country " +
           "AND (t.state IS NULL OR t.state = :state) " +
           "AND (t.city IS NULL OR t.city = :city) " +
           "AND t.status = 'Active' AND t.deletedAt IS NULL")
    List<Territory> findTerritoriesByLocation(
            @Param("country") String country,
            @Param("state") String state,
            @Param("city") String city);
}

