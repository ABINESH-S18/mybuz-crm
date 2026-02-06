package com.mybuz.payment.repository;

import com.mybuz.payment.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    
    Optional<Payment> findByIdAndDeletedAtIsNull(UUID id);
    
    List<Payment> findByDeletedAtIsNull();
    
    List<Payment> findByInvoiceIdAndDeletedAtIsNull(UUID invoiceId);
    
    List<Payment> findByOrderIdAndDeletedAtIsNull(UUID orderId);
    
    List<Payment> findByAccountIdAndDeletedAtIsNull(UUID accountId);
    
    List<Payment> findByStatusAndDeletedAtIsNull(String status);
    
    List<Payment> findByPaymentMethodAndDeletedAtIsNull(String paymentMethod);
    
    Optional<Payment> findByPaymentNumberAndDeletedAtIsNull(String paymentNumber);
    
    @Query("SELECT p FROM Payment p WHERE p.paymentDate BETWEEN :startDate AND :endDate " +
           "AND p.deletedAt IS NULL")
    List<Payment> findByPaymentDateBetween(@Param("startDate") LocalDate startDate, 
                                           @Param("endDate") LocalDate endDate);
    
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.invoiceId = :invoiceId " +
           "AND p.status = 'Completed' AND p.deletedAt IS NULL")
    java.math.BigDecimal getTotalPaidAmountForInvoice(@Param("invoiceId") UUID invoiceId);
    
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.accountId = :accountId " +
           "AND p.status = 'Completed' AND p.deletedAt IS NULL")
    java.math.BigDecimal getTotalPaidAmountForAccount(@Param("accountId") UUID accountId);
    
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.paymentDate BETWEEN :startDate AND :endDate " +
           "AND p.status = 'Completed' AND p.deletedAt IS NULL")
    java.math.BigDecimal getTotalPaymentsInPeriod(@Param("startDate") LocalDate startDate,
                                                  @Param("endDate") LocalDate endDate);
}

