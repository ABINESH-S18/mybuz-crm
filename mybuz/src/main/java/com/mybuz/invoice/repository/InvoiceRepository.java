package com.mybuz.invoice.repository;

import com.mybuz.invoice.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {
    
    Optional<Invoice> findByIdAndDeletedAtIsNull(UUID id);
    
    Optional<Invoice> findByInvoiceNumberAndDeletedAtIsNull(String invoiceNumber);
    
    List<Invoice> findByDeletedAtIsNull();
    
    @Query("SELECT i FROM Invoice i WHERE i.deletedAt IS NULL AND i.accountId = :accountId")
    List<Invoice> findByAccountId(@Param("accountId") UUID accountId);
    
    @Query("SELECT i FROM Invoice i WHERE i.deletedAt IS NULL AND i.contactId = :contactId")
    List<Invoice> findByContactId(@Param("contactId") UUID contactId);
    
    @Query("SELECT i FROM Invoice i WHERE i.deletedAt IS NULL AND i.opportunityId = :opportunityId")
    List<Invoice> findByOpportunityId(@Param("opportunityId") UUID opportunityId);
    
    @Query("SELECT i FROM Invoice i WHERE i.deletedAt IS NULL AND i.quoteId = :quoteId")
    List<Invoice> findByQuoteId(@Param("quoteId") UUID quoteId);
    
    @Query("SELECT i FROM Invoice i WHERE i.deletedAt IS NULL AND " +
           "(LOWER(i.subject) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(i.invoiceNumber) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Invoice> searchInvoices(@Param("search") String search);
    
    @Query("SELECT i FROM Invoice i WHERE i.deletedAt IS NULL AND i.status = :status")
    List<Invoice> findByStatus(@Param("status") String status);
    
    @Query("SELECT i FROM Invoice i WHERE i.deletedAt IS NULL AND i.dueDate < :date AND i.status NOT IN ('Paid', 'Cancelled')")
    List<Invoice> findOverdueInvoices(@Param("date") LocalDate date);
}

