package com.mybuz.account.repository;

import com.mybuz.account.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountRepository extends JpaRepository<Account, UUID> {
    
    Optional<Account> findByIdAndDeletedAtIsNull(UUID id);
    
    List<Account> findByDeletedAtIsNull();
    
    List<Account> findByParentIdAndDeletedAtIsNull(UUID parentId);
    
    List<Account> findByAssignedUserIdAndDeletedAtIsNull(UUID assignedUserId);
    
    @Query("SELECT a FROM Account a WHERE a.deletedAt IS NULL AND " +
           "(LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(a.email1) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(a.phoneOffice) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Account> searchAccounts(@Param("search") String search);
    
    @Query("SELECT a FROM Account a WHERE a.deletedAt IS NULL AND a.accountType = :accountType")
    List<Account> findByAccountType(@Param("accountType") String accountType);
}

