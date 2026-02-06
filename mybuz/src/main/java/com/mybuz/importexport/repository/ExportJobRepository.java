package com.mybuz.importexport.repository;

import com.mybuz.importexport.model.ExportJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExportJobRepository extends JpaRepository<ExportJob, UUID> {
    
    Optional<ExportJob> findById(UUID id);
    
    Page<ExportJob> findAll(Pageable pageable);
    
    Page<ExportJob> findByEntityType(String entityType, Pageable pageable);
    
    Page<ExportJob> findByStatus(String status, Pageable pageable);
    
    Page<ExportJob> findByCreatedBy(UUID createdBy, Pageable pageable);
    
    @Query("SELECT j FROM ExportJob j WHERE j.entityType = :entityType AND j.status = :status")
    Page<ExportJob> findByEntityTypeAndStatus(@Param("entityType") String entityType,
                                              @Param("status") String status,
                                              Pageable pageable);
    
    @Query("SELECT j FROM ExportJob j WHERE j.expiresAt < :now AND j.status = 'COMPLETED'")
    List<ExportJob> findExpiredExports(@Param("now") LocalDateTime now);
    
    List<ExportJob> findByStatusIn(List<String> statuses);
}

