package com.mybuz.cases.repository;

import com.mybuz.cases.model.Case;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CaseRepository extends JpaRepository<Case, UUID> {

    Optional<Case> findByIdAndDeletedAtIsNull(UUID id);

    Optional<Case> findByCaseNumberAndDeletedAtIsNull(String caseNumber);

    List<Case> findByDeletedAtIsNull();

    List<Case> findByAccountIdAndDeletedAtIsNull(UUID accountId);

    List<Case> findByContactIdAndDeletedAtIsNull(UUID contactId);

    List<Case> findByAssignedUserIdAndDeletedAtIsNull(UUID assignedUserId);

    @Query("SELECT c FROM Case c WHERE c.deletedAt IS NULL AND " +
            "(LOWER(c.subject) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(c.description) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(c.caseNumber) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Case> searchCases(@Param("search") String search);

    @Query("SELECT c FROM Case c WHERE c.deletedAt IS NULL AND c.status = :status")
    List<Case> findByStatus(@Param("status") String status);

    @Query("SELECT c FROM Case c WHERE c.deletedAt IS NULL AND c.priority = :priority")
    List<Case> findByPriority(@Param("priority") String priority);

    @Query("SELECT c FROM Case c WHERE c.deletedAt IS NULL AND c.type = :type")
    List<Case> findByType(@Param("type") String type);
}
