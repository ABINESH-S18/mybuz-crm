package com.mybuz.integration.repository;

import com.mybuz.integration.model.Integration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface IntegrationRepository extends JpaRepository<Integration, UUID> {
    
    Optional<Integration> findByIdAndDeletedAtIsNull(UUID id);
    
    List<Integration> findByDeletedAtIsNull();
    
    @Query("SELECT i FROM Integration i WHERE i.deletedAt IS NULL AND i.isActive = true AND i.status = 'Active'")
    List<Integration> findActiveIntegrations();
    
    @Query("SELECT i FROM Integration i WHERE i.deletedAt IS NULL AND i.integrationType = :type")
    List<Integration> findByIntegrationType(@Param("type") String type);
    
    @Query("SELECT i FROM Integration i WHERE i.deletedAt IS NULL AND i.provider = :provider")
    List<Integration> findByProvider(@Param("provider") String provider);
    
    @Query("SELECT i FROM Integration i WHERE i.deletedAt IS NULL AND " +
           "(LOWER(i.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(i.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Integration> searchIntegrations(@Param("search") String search);
}

