package com.mybuz.quote.repository;

import com.mybuz.quote.model.QuoteLineItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface QuoteLineItemRepository extends JpaRepository<QuoteLineItem, UUID> {
    
    List<QuoteLineItem> findByQuoteId(UUID quoteId);
    
    @Query("SELECT li FROM QuoteLineItem li WHERE li.quoteId = :quoteId ORDER BY li.sortOrder ASC")
    List<QuoteLineItem> findByQuoteIdOrderBySortOrder(@Param("quoteId") UUID quoteId);
    
    void deleteByQuoteId(UUID quoteId);
}

