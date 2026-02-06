package com.mybuz.businesshours.repository;

import com.mybuz.businesshours.model.BusinessHours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BusinessHoursRepository extends JpaRepository<BusinessHours, UUID> {
    
    List<BusinessHours> findByEntityTypeAndIsActiveTrueOrderByNameAsc(String entityType);
    
    Optional<BusinessHours> findByEntityTypeAndEntityIdAndIsActiveTrue(String entityType, String entityId);
    
    Optional<BusinessHours> findByIsDefaultTrueAndIsActiveTrue();
    
    @Modifying
    @Query("UPDATE BusinessHours bh SET bh.isDefault = false WHERE bh.entityType = :entityType")
    void clearDefaultForEntityType(@Param("entityType") String entityType);
}

