package com.mybuz.duplicate.repository;

import com.mybuz.duplicate.model.DuplicateRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DuplicateRecordRepository extends JpaRepository<DuplicateRecord, UUID> {
    
    List<DuplicateRecord> findByModuleNameAndStatus(String moduleName, String status);
    
    List<DuplicateRecord> findByModuleName(String moduleName);
    
    List<DuplicateRecord> findByStatus(String status);
    
    List<DuplicateRecord> findByPrimaryRecordIdOrDuplicateRecordId(UUID primaryRecordId, UUID duplicateRecordId);
    
    @Query("SELECT dr FROM DuplicateRecord dr WHERE dr.moduleName = :moduleName AND " +
           "(dr.primaryRecordId = :recordId OR dr.duplicateRecordId = :recordId) AND " +
           "dr.status = 'Pending'")
    List<DuplicateRecord> findPendingDuplicatesForRecord(@Param("moduleName") String moduleName, 
                                                           @Param("recordId") UUID recordId);
    
    Optional<DuplicateRecord> findByPrimaryRecordIdAndDuplicateRecordId(UUID primaryRecordId, UUID duplicateRecordId);
}

