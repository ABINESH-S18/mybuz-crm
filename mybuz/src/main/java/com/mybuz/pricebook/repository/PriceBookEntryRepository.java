package com.mybuz.pricebook.repository;

import com.mybuz.pricebook.model.PriceBookEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PriceBookEntryRepository extends JpaRepository<PriceBookEntry, UUID> {
    
    List<PriceBookEntry> findByPriceBookId(UUID priceBookId);
    
    Optional<PriceBookEntry> findByPriceBookIdAndProductId(UUID priceBookId, UUID productId);
    
    @Query("SELECT pbe FROM PriceBookEntry pbe " +
           "WHERE pbe.priceBook.id = :priceBookId " +
           "AND pbe.isActive = true " +
           "AND (pbe.effectiveDate IS NULL OR pbe.effectiveDate <= :date) " +
           "AND (pbe.expirationDate IS NULL OR pbe.expirationDate >= :date)")
    List<PriceBookEntry> findActiveEntriesByPriceBook(@Param("priceBookId") UUID priceBookId, @Param("date") LocalDate date);
    
    @Query("SELECT pbe FROM PriceBookEntry pbe " +
           "WHERE pbe.productId = :productId " +
           "AND pbe.priceBook.status = 'Active' " +
           "AND pbe.isActive = true " +
           "AND (pbe.effectiveDate IS NULL OR pbe.effectiveDate <= :date) " +
           "AND (pbe.expirationDate IS NULL OR pbe.expirationDate >= :date) " +
           "AND pbe.priceBook.deletedAt IS NULL " +
           "ORDER BY pbe.unitPrice ASC")
    List<PriceBookEntry> findProductPricing(@Param("productId") UUID productId, @Param("date") LocalDate date);
    
    @Query("SELECT pbe FROM PriceBookEntry pbe " +
           "WHERE pbe.productId = :productId " +
           "AND pbe.priceBook.id = :priceBookId " +
           "AND pbe.isActive = true " +
           "AND (:quantity IS NULL OR (pbe.minQuantity IS NULL OR pbe.minQuantity <= :quantity) " +
           "AND (pbe.maxQuantity IS NULL OR pbe.maxQuantity >= :quantity)) " +
           "AND (pbe.effectiveDate IS NULL OR pbe.effectiveDate <= :date) " +
           "AND (pbe.expirationDate IS NULL OR pbe.expirationDate >= :date)")
    Optional<PriceBookEntry> findProductPriceForQuantity(
            @Param("productId") UUID productId,
            @Param("priceBookId") UUID priceBookId,
            @Param("quantity") Integer quantity,
            @Param("date") LocalDate date);
}

