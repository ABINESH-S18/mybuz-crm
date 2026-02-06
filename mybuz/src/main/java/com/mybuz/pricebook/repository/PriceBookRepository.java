package com.mybuz.pricebook.repository;

import com.mybuz.pricebook.model.PriceBook;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PriceBookRepository extends JpaRepository<PriceBook, UUID> {
    
    Optional<PriceBook> findByIdAndDeletedAtIsNull(UUID id);
    
    List<PriceBook> findByDeletedAtIsNull();
    
    List<PriceBook> findByStatusAndDeletedAtIsNull(String status);
    
    Optional<PriceBook> findByIsDefaultTrueAndDeletedAtIsNull();
    
    List<PriceBook> findByAccountIdAndDeletedAtIsNull(UUID accountId);
    
    List<PriceBook> findByTerritoryIdAndDeletedAtIsNull(UUID territoryId);
    
    @Query("SELECT pb FROM PriceBook pb WHERE pb.status = 'Active' " +
           "AND (pb.effectiveDate IS NULL OR pb.effectiveDate <= :date) " +
           "AND (pb.expirationDate IS NULL OR pb.expirationDate >= :date) " +
           "AND pb.deletedAt IS NULL")
    List<PriceBook> findActivePriceBooks(@Param("date") LocalDate date);
    
    @Query("SELECT pb FROM PriceBook pb WHERE pb.accountId = :accountId " +
           "AND pb.status = 'Active' " +
           "AND (pb.effectiveDate IS NULL OR pb.effectiveDate <= :date) " +
           "AND (pb.expirationDate IS NULL OR pb.expirationDate >= :date) " +
           "AND pb.deletedAt IS NULL")
    List<PriceBook> findActivePriceBooksByAccount(@Param("accountId") UUID accountId, @Param("date") LocalDate date);
    
    @Query("SELECT pb FROM PriceBook pb WHERE pb.territoryId = :territoryId " +
           "AND pb.status = 'Active' " +
           "AND (pb.effectiveDate IS NULL OR pb.effectiveDate <= :date) " +
           "AND (pb.expirationDate IS NULL OR pb.expirationDate >= :date) " +
           "AND pb.deletedAt IS NULL")
    List<PriceBook> findActivePriceBooksByTerritory(@Param("territoryId") UUID territoryId, @Param("date") LocalDate date);
}

