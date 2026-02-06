package com.mybuz.payment.service;

import com.mybuz.payment.dto.PaymentDTO;
import com.mybuz.payment.dto.PaymentSummaryDTO;
import com.mybuz.payment.model.Payment;
import com.mybuz.payment.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class PaymentService {
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    public List<PaymentDTO> findAll() {
        return paymentRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<PaymentDTO> findById(UUID id) {
        return paymentRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }
    
    public List<PaymentDTO> findByInvoice(UUID invoiceId) {
        return paymentRepository.findByInvoiceIdAndDeletedAtIsNull(invoiceId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<PaymentDTO> findByOrder(UUID orderId) {
        return paymentRepository.findByOrderIdAndDeletedAtIsNull(orderId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<PaymentDTO> findByAccount(UUID accountId) {
        return paymentRepository.findByAccountIdAndDeletedAtIsNull(accountId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<PaymentDTO> findByStatus(String status) {
        return paymentRepository.findByStatusAndDeletedAtIsNull(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<PaymentDTO> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return paymentRepository.findByPaymentDateBetween(startDate, endDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public PaymentDTO create(PaymentDTO paymentDTO) {
        Payment payment = convertToEntity(paymentDTO);
        payment = paymentRepository.save(payment);
        return convertToDTO(payment);
    }
    
    public Optional<PaymentDTO> update(UUID id, PaymentDTO paymentDTO) {
        return paymentRepository.findByIdAndDeletedAtIsNull(id).map(payment -> {
            updateEntityFromDTO(payment, paymentDTO);
            payment = paymentRepository.save(payment);
            return convertToDTO(payment);
        });
    }
    
    public Optional<PaymentDTO> updateStatus(UUID id, String status) {
        return paymentRepository.findByIdAndDeletedAtIsNull(id).map(payment -> {
            payment.setStatus(status);
            payment = paymentRepository.save(payment);
            return convertToDTO(payment);
        });
    }
    
    public boolean delete(UUID id) {
        return paymentRepository.findByIdAndDeletedAtIsNull(id).map(payment -> {
            payment.setDeletedAt(LocalDateTime.now());
            paymentRepository.save(payment);
            return true;
        }).orElse(false);
    }
    
    public BigDecimal getTotalPaidForInvoice(UUID invoiceId) {
        BigDecimal total = paymentRepository.getTotalPaidAmountForInvoice(invoiceId);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    public BigDecimal getTotalPaidForAccount(UUID accountId) {
        BigDecimal total = paymentRepository.getTotalPaidAmountForAccount(accountId);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    public PaymentSummaryDTO getPaymentSummary(LocalDate startDate, LocalDate endDate, UUID accountId) {
        List<Payment> payments;
        
        if (accountId != null) {
            payments = paymentRepository.findByAccountIdAndDeletedAtIsNull(accountId).stream()
                    .filter(p -> p.getPaymentDate().isAfter(startDate.minusDays(1)) && 
                                p.getPaymentDate().isBefore(endDate.plusDays(1)))
                    .collect(Collectors.toList());
        } else {
            payments = paymentRepository.findByPaymentDateBetween(startDate, endDate);
        }
        
        PaymentSummaryDTO summary = new PaymentSummaryDTO();
        summary.setStartDate(startDate);
        summary.setEndDate(endDate);
        summary.setPaymentCount(payments.size());
        
        BigDecimal totalPayments = payments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        summary.setTotalPayments(totalPayments);
        
        BigDecimal totalPending = payments.stream()
                .filter(p -> "Pending".equals(p.getStatus()))
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        summary.setTotalPending(totalPending);
        
        BigDecimal totalCompleted = payments.stream()
                .filter(p -> "Completed".equals(p.getStatus()))
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        summary.setTotalCompleted(totalCompleted);
        
        BigDecimal totalFailed = payments.stream()
                .filter(p -> "Failed".equals(p.getStatus()))
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        summary.setTotalFailed(totalFailed);
        
        BigDecimal totalRefunded = payments.stream()
                .filter(p -> "Refunded".equals(p.getStatus()))
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        summary.setTotalRefunded(totalRefunded);
        
        // Payments by method
        Map<String, BigDecimal> byMethod = payments.stream()
                .filter(p -> p.getPaymentMethod() != null)
                .collect(Collectors.groupingBy(
                        Payment::getPaymentMethod,
                        Collectors.reducing(BigDecimal.ZERO, Payment::getAmount, BigDecimal::add)
                ));
        summary.setPaymentsByMethod(byMethod);
        
        // Payments by status
        Map<String, Integer> byStatus = payments.stream()
                .filter(p -> p.getStatus() != null)
                .collect(Collectors.groupingBy(
                        Payment::getStatus,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));
        summary.setPaymentsByStatus(byStatus);
        
        return summary;
    }
    
    private PaymentDTO convertToDTO(Payment payment) {
        PaymentDTO dto = new PaymentDTO();
        dto.setId(payment.getId().toString());
        dto.setPaymentNumber(payment.getPaymentNumber());
        dto.setInvoiceId(payment.getInvoiceId().toString());
        dto.setOrderId(payment.getOrderId() != null ? payment.getOrderId().toString() : null);
        dto.setAccountId(payment.getAccountId() != null ? payment.getAccountId().toString() : null);
        dto.setContactId(payment.getContactId() != null ? payment.getContactId().toString() : null);
        dto.setAmount(payment.getAmount());
        dto.setCurrencyId(payment.getCurrencyId() != null ? payment.getCurrencyId().toString() : null);
        dto.setPaymentDate(payment.getPaymentDate());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setPaymentType(payment.getPaymentType());
        dto.setStatus(payment.getStatus());
        dto.setReferenceNumber(payment.getReferenceNumber());
        dto.setBankName(payment.getBankName());
        dto.setCheckNumber(payment.getCheckNumber());
        dto.setCreditCardLast4(payment.getCreditCardLast4());
        dto.setCreditCardType(payment.getCreditCardType());
        dto.setTransactionId(payment.getTransactionId());
        dto.setNotes(payment.getNotes());
        dto.setAssignedUserId(payment.getAssignedUserId() != null ? payment.getAssignedUserId().toString() : null);
        dto.setCreatedAt(payment.getCreatedAt());
        dto.setUpdatedAt(payment.getUpdatedAt());
        return dto;
    }
    
    private Payment convertToEntity(PaymentDTO dto) {
        Payment payment = new Payment();
        updateEntityFromDTO(payment, dto);
        return payment;
    }
    
    private void updateEntityFromDTO(Payment payment, PaymentDTO dto) {
        if (dto.getInvoiceId() != null) payment.setInvoiceId(UUID.fromString(dto.getInvoiceId()));
        if (dto.getOrderId() != null) payment.setOrderId(UUID.fromString(dto.getOrderId()));
        if (dto.getAccountId() != null) payment.setAccountId(UUID.fromString(dto.getAccountId()));
        if (dto.getContactId() != null) payment.setContactId(UUID.fromString(dto.getContactId()));
        if (dto.getAmount() != null) payment.setAmount(dto.getAmount());
        if (dto.getCurrencyId() != null) payment.setCurrencyId(UUID.fromString(dto.getCurrencyId()));
        if (dto.getPaymentDate() != null) payment.setPaymentDate(dto.getPaymentDate());
        if (dto.getPaymentMethod() != null) payment.setPaymentMethod(dto.getPaymentMethod());
        if (dto.getPaymentType() != null) payment.setPaymentType(dto.getPaymentType());
        if (dto.getStatus() != null) payment.setStatus(dto.getStatus());
        if (dto.getReferenceNumber() != null) payment.setReferenceNumber(dto.getReferenceNumber());
        if (dto.getBankName() != null) payment.setBankName(dto.getBankName());
        if (dto.getCheckNumber() != null) payment.setCheckNumber(dto.getCheckNumber());
        if (dto.getCreditCardLast4() != null) payment.setCreditCardLast4(dto.getCreditCardLast4());
        if (dto.getCreditCardType() != null) payment.setCreditCardType(dto.getCreditCardType());
        if (dto.getTransactionId() != null) payment.setTransactionId(dto.getTransactionId());
        if (dto.getNotes() != null) payment.setNotes(dto.getNotes());
        if (dto.getAssignedUserId() != null) payment.setAssignedUserId(UUID.fromString(dto.getAssignedUserId()));
    }
}

