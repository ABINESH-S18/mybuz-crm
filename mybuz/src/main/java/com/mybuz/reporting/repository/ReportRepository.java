package com.mybuz.reporting.repository;

import com.mybuz.reporting.model.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReportRepository extends JpaRepository<Report, UUID> {
    
    List<Report> findByEntityTypeAndIsActiveTrueOrderByReportNameAsc(String entityType);
    
    List<Report> findByCategoryAndIsActiveTrueOrderByReportNameAsc(String category);
    
    List<Report> findByIsSharedTrueAndIsActiveTrueOrderByReportNameAsc();
    
    List<Report> findByCreatedByAndIsActiveTrueOrderByCreatedAtDesc(String createdBy);
    
    Optional<Report> findByReportNameAndEntityType(String reportName, String entityType);
}

