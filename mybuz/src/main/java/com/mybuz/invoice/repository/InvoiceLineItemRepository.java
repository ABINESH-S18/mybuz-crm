package com.mybuz.invoice.repository;

import com.mybuz.invoice.model.InvoiceLineItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface InvoiceLineItemRepository extends JpaRepository<InvoiceLineItem, UUID> {
    
    List<InvoiceLineItem> findByInvoiceId(UUID invoiceId);
    
    @Query("SELECT li FROM InvoiceLineItem li WHERE li.invoiceId = :invoiceId ORDER BY li.sortOrder ASC")
    List<InvoiceLineItem> findByInvoiceIdOrderBySortOrder(@Param("invoiceId") UUID invoiceId);
    
    void deleteByInvoiceId(UUID invoiceId);
}

