package com.mybuz.lead.repository;

import com.mybuz.lead.model.Lead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LeadRepository extends JpaRepository<Lead, UUID> {
    
    Optional<Lead> findByIdAndDeletedAtIsNull(UUID id);
    
    List<Lead> findByDeletedAtIsNull();
    
    List<Lead> findByAssignedUserIdAndDeletedAtIsNull(UUID assignedUserId);
    
    List<Lead> findByConvertedAndDeletedAtIsNull(Boolean converted);
    
    @Query("SELECT l FROM Lead l WHERE l.deletedAt IS NULL AND " +
           "(LOWER(l.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(l.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(l.email1) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(l.phoneMobile) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(l.accountName) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Lead> searchLeads(@Param("search") String search);
    
    @Query("SELECT l FROM Lead l WHERE l.deletedAt IS NULL AND l.leadSource = :leadSource")
    List<Lead> findByLeadSource(@Param("leadSource") String leadSource);
    
    @Query("SELECT l FROM Lead l WHERE l.deletedAt IS NULL AND l.status = :status")
    List<Lead> findByStatus(@Param("status") String status);
}

