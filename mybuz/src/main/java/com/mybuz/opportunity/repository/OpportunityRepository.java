package com.mybuz.opportunity.repository;

import com.mybuz.opportunity.model.Opportunity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OpportunityRepository extends JpaRepository<Opportunity, UUID> {
    
    Optional<Opportunity> findByIdAndDeletedAtIsNull(UUID id);
    
    List<Opportunity> findByDeletedAtIsNull();
    
    List<Opportunity> findByAccountIdAndDeletedAtIsNull(UUID accountId);
    
    List<Opportunity> findByContactIdAndDeletedAtIsNull(UUID contactId);
    
    List<Opportunity> findByAssignedUserIdAndDeletedAtIsNull(UUID assignedUserId);
    
    @Query("SELECT o FROM Opportunity o WHERE o.deletedAt IS NULL AND " +
           "(LOWER(o.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(o.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Opportunity> searchOpportunities(@Param("search") String search);
    
    @Query("SELECT o FROM Opportunity o WHERE o.deletedAt IS NULL AND o.salesStage = :salesStage")
    List<Opportunity> findBySalesStage(@Param("salesStage") String salesStage);
    
    @Query("SELECT o FROM Opportunity o WHERE o.deletedAt IS NULL AND o.salesStage IN :stages")
    List<Opportunity> findBySalesStages(@Param("stages") List<String> stages);
}

