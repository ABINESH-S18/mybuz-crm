package com.mybuz.product.repository;

import com.mybuz.product.model.InventoryMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface InventoryMovementRepository extends JpaRepository<InventoryMovement, UUID> {
    
    List<InventoryMovement> findByProductIdOrderByCreatedAtDesc(UUID productId);
    
    List<InventoryMovement> findByVariantIdOrderByCreatedAtDesc(UUID variantId);
    
    List<InventoryMovement> findByReferenceTypeAndReferenceId(String referenceType, UUID referenceId);
    
    @Query("SELECT m FROM InventoryMovement m WHERE m.product.id = :productId " +
           "AND m.createdAt BETWEEN :startDate AND :endDate ORDER BY m.createdAt DESC")
    List<InventoryMovement> findByProductIdAndDateRange(@Param("productId") UUID productId,
                                                         @Param("startDate") LocalDateTime startDate,
                                                         @Param("endDate") LocalDateTime endDate);
}

