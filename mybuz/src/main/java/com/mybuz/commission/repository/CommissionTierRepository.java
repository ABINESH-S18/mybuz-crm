package com.mybuz.commission.repository;

import com.mybuz.commission.model.CommissionTier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CommissionTierRepository extends JpaRepository<CommissionTier, UUID> {
    
    List<CommissionTier> findByCommissionPlanIdOrderByTierNumberAsc(UUID commissionPlanId);
    
    @Query("SELECT t FROM CommissionTier t WHERE t.commissionPlan.id = :planId " +
           "AND (:amount >= t.minAmount OR t.minAmount IS NULL) " +
           "AND (:amount < t.maxAmount OR t.maxAmount IS NULL) " +
           "ORDER BY t.tierNumber ASC")
    Optional<CommissionTier> findTierForAmount(@Param("planId") UUID planId, @Param("amount") BigDecimal amount);
}

