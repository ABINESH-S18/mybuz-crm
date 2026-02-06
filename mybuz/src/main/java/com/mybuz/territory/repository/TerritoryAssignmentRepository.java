package com.mybuz.territory.repository;

import com.mybuz.territory.model.TerritoryAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TerritoryAssignmentRepository extends JpaRepository<TerritoryAssignment, UUID> {
    
    List<TerritoryAssignment> findByTerritoryId(UUID territoryId);
    
    List<TerritoryAssignment> findByUserId(UUID userId);
    
    @Query("SELECT ta FROM TerritoryAssignment ta WHERE ta.userId = :userId " +
           "AND ta.isActive = true " +
           "AND (ta.startDate IS NULL OR ta.startDate <= :date) " +
           "AND (ta.endDate IS NULL OR ta.endDate >= :date)")
    List<TerritoryAssignment> findActiveAssignmentsByUser(@Param("userId") UUID userId, @Param("date") LocalDate date);
    
    @Query("SELECT ta FROM TerritoryAssignment ta WHERE ta.territory.id = :territoryId " +
           "AND ta.isActive = true " +
           "AND (ta.startDate IS NULL OR ta.startDate <= :date) " +
           "AND (ta.endDate IS NULL OR ta.endDate >= :date)")
    List<TerritoryAssignment> findActiveAssignmentsByTerritory(@Param("territoryId") UUID territoryId, @Param("date") LocalDate date);
    
    Optional<TerritoryAssignment> findByTerritoryIdAndUserIdAndIsActiveTrue(UUID territoryId, UUID userId);
}

