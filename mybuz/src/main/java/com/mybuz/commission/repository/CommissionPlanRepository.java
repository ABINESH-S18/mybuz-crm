package com.mybuz.commission.repository;

import com.mybuz.commission.model.CommissionPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CommissionPlanRepository extends JpaRepository<CommissionPlan, UUID> {
    
    Optional<CommissionPlan> findByIdAndDeletedAtIsNull(UUID id);
    
    List<CommissionPlan> findByDeletedAtIsNull();
    
    List<CommissionPlan> findByIsActiveTrueAndDeletedAtIsNull();
    
    List<CommissionPlan> findByIsActiveTrueAndDeletedAtIsNullAndValidFromLessThanEqualAndValidToGreaterThanEqual(
            LocalDate date, LocalDate date2);
}

