package com.mybuz.payment.controller;

import com.mybuz.payment.dto.PaymentDTO;
import com.mybuz.payment.dto.PaymentSummaryDTO;
import com.mybuz.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
//@CrossOrigin(origins = "*")
public class PaymentController {
    
    @Autowired
    private PaymentService paymentService;
    
    @GetMapping
    public ResponseEntity<List<PaymentDTO>> getAllPayments(
            @RequestParam(required = false) UUID invoiceId,
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) UUID accountId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        if (invoiceId != null) {
            return ResponseEntity.ok(paymentService.findByInvoice(invoiceId));
        }
        
        if (orderId != null) {
            return ResponseEntity.ok(paymentService.findByOrder(orderId));
        }
        
        if (accountId != null) {
            return ResponseEntity.ok(paymentService.findByAccount(accountId));
        }
        
        if (status != null && !status.isEmpty()) {
            return ResponseEntity.ok(paymentService.findByStatus(status));
        }
        
        if (startDate != null && endDate != null) {
            return ResponseEntity.ok(paymentService.findByDateRange(startDate, endDate));
        }
        
        return ResponseEntity.ok(paymentService.findAll());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<PaymentDTO> getPaymentById(@PathVariable UUID id) {
        return paymentService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/summary")
    public ResponseEntity<PaymentSummaryDTO> getPaymentSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID accountId) {
        PaymentSummaryDTO summary = paymentService.getPaymentSummary(startDate, endDate, accountId);
        return ResponseEntity.ok(summary);
    }
    
    @GetMapping("/invoice/{invoiceId}/total")
    public ResponseEntity<BigDecimal> getTotalPaidForInvoice(@PathVariable UUID invoiceId) {
        BigDecimal total = paymentService.getTotalPaidForInvoice(invoiceId);
        return ResponseEntity.ok(total);
    }
    
    @GetMapping("/account/{accountId}/total")
    public ResponseEntity<BigDecimal> getTotalPaidForAccount(@PathVariable UUID accountId) {
        BigDecimal total = paymentService.getTotalPaidForAccount(accountId);
        return ResponseEntity.ok(total);
    }
    
    @PostMapping
    public ResponseEntity<PaymentDTO> createPayment(@Valid @RequestBody PaymentDTO paymentDTO) {
        PaymentDTO created = paymentService.create(paymentDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<PaymentDTO> updatePayment(@PathVariable UUID id, 
                                                    @Valid @RequestBody PaymentDTO paymentDTO) {
        return paymentService.update(id, paymentDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PatchMapping("/{id}/status")
    public ResponseEntity<PaymentDTO> updateStatus(@PathVariable UUID id, 
                                                   @RequestParam String status) {
        return paymentService.updateStatus(id, status)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePayment(@PathVariable UUID id) {
        if (paymentService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

