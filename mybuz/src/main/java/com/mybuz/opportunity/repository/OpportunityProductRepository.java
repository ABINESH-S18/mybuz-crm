package com.mybuz.opportunity.repository;

import com.mybuz.opportunity.model.OpportunityProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OpportunityProductRepository extends JpaRepository<OpportunityProduct, UUID> {
    
    List<OpportunityProduct> findByOpportunityIdOrderBySortOrderAsc(UUID opportunityId);
    
    @Modifying
    @Query("DELETE FROM OpportunityProduct op WHERE op.opportunityId = :opportunityId")
    void deleteByOpportunityId(@Param("opportunityId") UUID opportunityId);
    
    @Query("SELECT SUM(op.lineTotal) FROM OpportunityProduct op WHERE op.opportunityId = :opportunityId")
    java.math.BigDecimal getTotalAmountByOpportunityId(@Param("opportunityId") UUID opportunityId);
    
    List<OpportunityProduct> findByProductId(UUID productId);
}

