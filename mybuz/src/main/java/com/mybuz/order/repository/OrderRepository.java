package com.mybuz.order.repository;

import com.mybuz.order.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {
    
    Optional<Order> findByIdAndDeletedAtIsNull(UUID id);
    
    List<Order> findByDeletedAtIsNull();
    
    List<Order> findByAccountIdAndDeletedAtIsNull(UUID accountId);
    
    List<Order> findByContactIdAndDeletedAtIsNull(UUID contactId);
    
    List<Order> findByOpportunityIdAndDeletedAtIsNull(UUID opportunityId);
    
    List<Order> findByQuoteIdAndDeletedAtIsNull(UUID quoteId);
    
    List<Order> findByStatusAndDeletedAtIsNull(String status);
    
    List<Order> findByPaymentStatusAndDeletedAtIsNull(String paymentStatus);
    
    @Query("SELECT o FROM Order o WHERE o.orderDate BETWEEN :startDate AND :endDate AND o.deletedAt IS NULL")
    List<Order> findByOrderDateBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT o FROM Order o WHERE o.assignedUserId = :userId AND o.deletedAt IS NULL")
    List<Order> findByAssignedUserId(@Param("userId") UUID userId);
    
    Optional<Order> findByOrderNumberAndDeletedAtIsNull(String orderNumber);
}

