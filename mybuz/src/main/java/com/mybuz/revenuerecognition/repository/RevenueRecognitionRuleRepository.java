package com.mybuz.revenuerecognition.repository;

import com.mybuz.revenuerecognition.model.RevenueRecognitionRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RevenueRecognitionRuleRepository extends JpaRepository<RevenueRecognitionRule, UUID> {
    
    Optional<RevenueRecognitionRule> findByIdAndDeletedAtIsNull(UUID id);
    
    List<RevenueRecognitionRule> findByDeletedAtIsNull();
    
    List<RevenueRecognitionRule> findByIsActiveTrueAndDeletedAtIsNull();
    
    @Query("SELECT r FROM RevenueRecognitionRule r WHERE r.entityType = :entityType " +
           "AND (r.productCategory = :productCategory OR r.productCategory IS NULL) " +
           "AND r.isActive = true AND r.deletedAt IS NULL " +
           "ORDER BY r.productCategory DESC NULLS LAST")
    List<RevenueRecognitionRule> findMatchingRule(
            @Param("entityType") String entityType,
            @Param("productCategory") String productCategory);
}

