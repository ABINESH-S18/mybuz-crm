package com.mybuz.commission.repository;

import com.mybuz.commission.model.Commission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CommissionRepository extends JpaRepository<Commission, UUID> {
    
    Optional<Commission> findByIdAndDeletedAtIsNull(UUID id);
    
    List<Commission> findByDeletedAtIsNull();
    
    List<Commission> findByUserIdAndDeletedAtIsNull(UUID userId);
    
    List<Commission> findByStatusAndDeletedAtIsNull(String status);
    
    List<Commission> findByEntityIdAndEntityTypeAndDeletedAtIsNull(UUID entityId, String entityType);
    
    @Query("SELECT c FROM Commission c WHERE c.userId = :userId " +
           "AND c.commissionDate BETWEEN :startDate AND :endDate " +
           "AND c.deletedAt IS NULL")
    List<Commission> findByUserIdAndDateRange(@Param("userId") UUID userId,
                                              @Param("startDate") LocalDate startDate,
                                              @Param("endDate") LocalDate endDate);
    
    @Query("SELECT SUM(c.commissionAmount) FROM Commission c WHERE c.userId = :userId " +
           "AND c.status = :status AND c.deletedAt IS NULL")
    java.math.BigDecimal getTotalCommissionByUserAndStatus(@Param("userId") UUID userId,
                                                            @Param("status") String status);
    
    @Query("SELECT SUM(c.commissionAmount) FROM Commission c WHERE c.userId = :userId " +
           "AND c.commissionDate BETWEEN :startDate AND :endDate " +
           "AND c.deletedAt IS NULL")
    java.math.BigDecimal getTotalCommissionInPeriod(@Param("userId") UUID userId,
                                                    @Param("startDate") LocalDate startDate,
                                                    @Param("endDate") LocalDate endDate);
}

