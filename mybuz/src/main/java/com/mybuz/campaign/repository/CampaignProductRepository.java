package com.mybuz.campaign.repository;

import com.mybuz.campaign.model.CampaignProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CampaignProductRepository extends JpaRepository<CampaignProduct, UUID> {
    
    List<CampaignProduct> findByCampaignId(UUID campaignId);
    
    @Modifying
    @Query("DELETE FROM CampaignProduct cp WHERE cp.campaignId = :campaignId")
    void deleteByCampaignId(@Param("campaignId") UUID campaignId);
    
    List<CampaignProduct> findByProductId(UUID productId);
    
    @Query("SELECT cp FROM CampaignProduct cp WHERE cp.campaignId = :campaignId AND cp.isPrimary = true")
    CampaignProduct findPrimaryProductByCampaignId(@Param("campaignId") UUID campaignId);
}

