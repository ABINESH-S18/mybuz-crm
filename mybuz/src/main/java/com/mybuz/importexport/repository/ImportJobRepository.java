package com.mybuz.importexport.repository;

import com.mybuz.importexport.model.ImportJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ImportJobRepository extends JpaRepository<ImportJob, UUID> {
    
    Optional<ImportJob> findById(UUID id);
    
    Page<ImportJob> findAll(Pageable pageable);
    
    Page<ImportJob> findByEntityType(String entityType, Pageable pageable);
    
    Page<ImportJob> findByStatus(String status, Pageable pageable);
    
    Page<ImportJob> findByCreatedBy(UUID createdBy, Pageable pageable);
    
    @Query("SELECT j FROM ImportJob j WHERE j.entityType = :entityType AND j.status = :status")
    Page<ImportJob> findByEntityTypeAndStatus(@Param("entityType") String entityType,
                                               @Param("status") String status,
                                               Pageable pageable);
    
    List<ImportJob> findByStatusIn(List<String> statuses);
}

