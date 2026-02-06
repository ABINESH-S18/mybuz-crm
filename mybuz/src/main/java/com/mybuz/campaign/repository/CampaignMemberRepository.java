package com.mybuz.campaign.repository;

import com.mybuz.campaign.model.CampaignMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CampaignMemberRepository extends JpaRepository<CampaignMember, UUID> {
    
    List<CampaignMember> findByCampaignId(UUID campaignId);
    
    @Query("SELECT cm FROM CampaignMember cm WHERE cm.campaignId = :campaignId AND cm.relatedType = :relatedType")
    List<CampaignMember> findByCampaignIdAndRelatedType(@Param("campaignId") UUID campaignId, 
                                                         @Param("relatedType") String relatedType);
    
    @Query("SELECT cm FROM CampaignMember cm WHERE cm.relatedType = :relatedType AND cm.relatedId = :relatedId")
    List<CampaignMember> findByRelatedTypeAndRelatedId(@Param("relatedType") String relatedType, 
                                                         @Param("relatedId") UUID relatedId);
    
    Optional<CampaignMember> findByCampaignIdAndRelatedTypeAndRelatedId(UUID campaignId, 
                                                                         String relatedType, 
                                                                         UUID relatedId);
    
    void deleteByCampaignId(UUID campaignId);
}

