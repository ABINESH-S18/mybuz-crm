package com.mybuz.lead.repository;

import com.mybuz.lead.model.LeadProductInterest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LeadProductInterestRepository extends JpaRepository<LeadProductInterest, UUID> {
    
    List<LeadProductInterest> findByLeadId(UUID leadId);
    
    @Modifying
    @Query("DELETE FROM LeadProductInterest lpi WHERE lpi.leadId = :leadId")
    void deleteByLeadId(@Param("leadId") UUID leadId);
    
    List<LeadProductInterest> findByProductId(UUID productId);
    
    @Query("SELECT lpi FROM LeadProductInterest lpi WHERE lpi.leadId = :leadId AND lpi.interestLevel = :interestLevel")
    List<LeadProductInterest> findByLeadIdAndInterestLevel(@Param("leadId") UUID leadId, @Param("interestLevel") String interestLevel);
}

