package com.mybuz.contract.repository;

import com.mybuz.contract.model.Contract;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ContractRepository extends JpaRepository<Contract, UUID> {
    
    List<Contract> findByDeletedAtIsNull();
    
    Optional<Contract> findByIdAndDeletedAtIsNull(UUID id);
    
    Optional<Contract> findByContractNumberAndDeletedAtIsNull(String contractNumber);
    
    List<Contract> findByAccountIdAndDeletedAtIsNull(UUID accountId);
    
    List<Contract> findByStatusAndDeletedAtIsNull(String status);
    
    List<Contract> findByContractTypeAndDeletedAtIsNull(String contractType);
    
    List<Contract> findByAssignedToAndDeletedAtIsNull(UUID assignedTo);
    
    @Query("SELECT c FROM Contract c WHERE c.deletedAt IS NULL AND " +
           "(LOWER(c.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.contractNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<Contract> searchContracts(@Param("searchTerm") String searchTerm);
    
    @Query("SELECT c FROM Contract c WHERE c.deletedAt IS NULL AND " +
           "c.endDate BETWEEN :startDate AND :endDate")
    List<Contract> findContractsExpiringBetween(@Param("startDate") LocalDate startDate, 
                                                 @Param("endDate") LocalDate endDate);
    
    @Query("SELECT c FROM Contract c WHERE c.deletedAt IS NULL AND " +
           "c.endDate <= :date AND c.status = 'Active'")
    List<Contract> findExpiringContracts(@Param("date") LocalDate date);
    
    @Query("SELECT c FROM Contract c WHERE c.deletedAt IS NULL AND " +
           "c.autoRenew = true AND c.renewalDate <= :date AND c.status = 'Active'")
    List<Contract> findContractsDueForRenewal(@Param("date") LocalDate date);
    
    @Query("SELECT c FROM Contract c WHERE c.deletedAt IS NULL AND " +
           "c.parentContractId = :parentId ORDER BY c.version DESC")
    List<Contract> findContractVersions(@Param("parentId") UUID parentId);
    
    @Query("SELECT c FROM Contract c WHERE c.deletedAt IS NULL AND " +
           "c.daysUntilExpiration <= :days AND c.daysUntilExpiration > 0 AND " +
           "c.expirationAlertSent = false AND c.status = 'Active'")
    List<Contract> findContractsNeedingExpirationAlert(@Param("days") Integer days);
}

