package com.mybuz.quote.repository;

import com.mybuz.quote.model.Quote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface QuoteRepository extends JpaRepository<Quote, UUID> {
    
    Optional<Quote> findByIdAndDeletedAtIsNull(UUID id);
    
    Optional<Quote> findByQuoteNumberAndDeletedAtIsNull(String quoteNumber);
    
    List<Quote> findByDeletedAtIsNull();
    
    @Query("SELECT q FROM Quote q WHERE q.deletedAt IS NULL AND q.accountId = :accountId")
    List<Quote> findByAccountId(@Param("accountId") UUID accountId);
    
    @Query("SELECT q FROM Quote q WHERE q.deletedAt IS NULL AND q.contactId = :contactId")
    List<Quote> findByContactId(@Param("contactId") UUID contactId);
    
    @Query("SELECT q FROM Quote q WHERE q.deletedAt IS NULL AND q.opportunityId = :opportunityId")
    List<Quote> findByOpportunityId(@Param("opportunityId") UUID opportunityId);
    
    @Query("SELECT q FROM Quote q WHERE q.deletedAt IS NULL AND q.assignedUserId = :userId")
    List<Quote> findByAssignedUserId(@Param("userId") UUID userId);
    
    @Query("SELECT q FROM Quote q WHERE q.deletedAt IS NULL AND " +
           "(LOWER(q.subject) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(q.quoteNumber) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Quote> searchQuotes(@Param("search") String search);
    
    @Query("SELECT q FROM Quote q WHERE q.deletedAt IS NULL AND q.status = :status")
    List<Quote> findByStatus(@Param("status") String status);
    
    @Query("SELECT q FROM Quote q WHERE q.deletedAt IS NULL AND q.expirationDate < :date")
    List<Quote> findExpiredQuotes(@Param("date") LocalDate date);
}

