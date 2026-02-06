package com.mybuz.invoice.repository;

import com.mybuz.invoice.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository("invoicePaymentRepository")
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    List<Payment> findByInvoiceId(UUID invoiceId);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.invoiceId = :invoiceId")
    java.math.BigDecimal getTotalPaidByInvoiceId(@Param("invoiceId") UUID invoiceId);
}
