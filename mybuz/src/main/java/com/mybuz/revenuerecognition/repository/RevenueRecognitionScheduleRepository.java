package com.mybuz.revenuerecognition.repository;

import com.mybuz.revenuerecognition.model.RevenueRecognitionSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RevenueRecognitionScheduleRepository extends JpaRepository<RevenueRecognitionSchedule, UUID> {
    
    Optional<RevenueRecognitionSchedule> findById(UUID id);
    
    List<RevenueRecognitionSchedule> findByEntityIdAndEntityType(UUID entityId, String entityType);
    
    List<RevenueRecognitionSchedule> findByStatus(String status);
    
    List<RevenueRecognitionSchedule> findByAccountId(UUID accountId);
    
    @Query("SELECT s FROM RevenueRecognitionSchedule s WHERE s.scheduledDate <= :date " +
           "AND s.status = 'Scheduled'")
    List<RevenueRecognitionSchedule> findScheduledForRecognition(@Param("date") LocalDate date);
    
    @Query("SELECT SUM(s.recognizedAmount) FROM RevenueRecognitionSchedule s " +
           "WHERE s.accountId = :accountId AND s.status = 'Recognized'")
    java.math.BigDecimal getTotalRecognizedRevenue(@Param("accountId") UUID accountId);
    
    @Query("SELECT SUM(s.deferredAmount) FROM RevenueRecognitionSchedule s " +
           "WHERE s.accountId = :accountId AND s.status = 'Scheduled'")
    java.math.BigDecimal getTotalDeferredRevenue(@Param("accountId") UUID accountId);
    
    @Query("SELECT SUM(s.recognizedAmount) FROM RevenueRecognitionSchedule s " +
           "WHERE s.recognitionDate BETWEEN :startDate AND :endDate " +
           "AND s.status = 'Recognized'")
    java.math.BigDecimal getRecognizedRevenueInPeriod(@Param("startDate") LocalDate startDate,
                                                       @Param("endDate") LocalDate endDate);
}

