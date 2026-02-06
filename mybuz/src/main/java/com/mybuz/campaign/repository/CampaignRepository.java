package com.mybuz.campaign.repository;

import com.mybuz.campaign.model.Campaign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CampaignRepository extends JpaRepository<Campaign, UUID> {
    
    Optional<Campaign> findByIdAndDeletedAtIsNull(UUID id);
    
    List<Campaign> findByDeletedAtIsNull();
    
    @Query("SELECT c FROM Campaign c WHERE c.deletedAt IS NULL AND c.assignedUserId = :userId")
    List<Campaign> findByAssignedUserId(@Param("userId") UUID userId);
    
    @Query("SELECT c FROM Campaign c WHERE c.deletedAt IS NULL AND " +
           "(LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(c.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Campaign> searchCampaigns(@Param("search") String search);
    
    @Query("SELECT c FROM Campaign c WHERE c.deletedAt IS NULL AND c.status = :status")
    List<Campaign> findByStatus(@Param("status") String status);
    
    @Query("SELECT c FROM Campaign c WHERE c.deletedAt IS NULL AND c.campaignType = :type")
    List<Campaign> findByCampaignType(@Param("type") String type);
    
    @Query("SELECT c FROM Campaign c WHERE c.deletedAt IS NULL AND " +
           "c.startDate <= :date AND (c.endDate IS NULL OR c.endDate >= :date)")
    List<Campaign> findActiveCampaigns(@Param("date") LocalDate date);
}

