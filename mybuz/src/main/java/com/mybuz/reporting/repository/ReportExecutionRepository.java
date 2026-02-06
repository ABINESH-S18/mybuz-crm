package com.mybuz.reporting.repository;

import com.mybuz.reporting.model.ReportExecution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface ReportExecutionRepository extends JpaRepository<ReportExecution, UUID> {
    
    List<ReportExecution> findByReportIdOrderByExecutedAtDesc(UUID reportId);
    
    List<ReportExecution> findByExecutedByOrderByExecutedAtDesc(String executedBy);
    
    @Query("SELECT re FROM ReportExecution re WHERE re.reportId = :reportId AND re.executedAt >= :startDate ORDER BY re.executedAt DESC")
    List<ReportExecution> findByReportIdAndDateRange(@Param("reportId") UUID reportId, @Param("startDate") LocalDateTime startDate);
    
    @Query("SELECT COUNT(re) FROM ReportExecution re WHERE re.reportId = :reportId")
    Long countByReportId(@Param("reportId") UUID reportId);
}

