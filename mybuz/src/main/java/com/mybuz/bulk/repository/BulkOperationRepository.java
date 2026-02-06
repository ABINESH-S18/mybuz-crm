package com.mybuz.bulk.repository;

import com.mybuz.bulk.model.BulkOperation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BulkOperationRepository extends JpaRepository<BulkOperation, UUID> {
    
    List<BulkOperation> findByModuleName(String moduleName);
    
    List<BulkOperation> findByStatus(String status);
    
    List<BulkOperation> findByOperationType(String operationType);
    
    @Query("SELECT bo FROM BulkOperation bo WHERE bo.moduleName = :moduleName AND bo.status = :status")
    List<BulkOperation> findByModuleNameAndStatus(@Param("moduleName") String moduleName, 
                                                   @Param("status") String status);
    
    @Query("SELECT bo FROM BulkOperation bo WHERE bo.initiatedBy = :userId ORDER BY bo.createdAt DESC")
    List<BulkOperation> findByInitiatedBy(@Param("userId") UUID userId);
    
    Optional<BulkOperation> findByIdAndStatus(UUID id, String status);
}

