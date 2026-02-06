package com.mybuz.invoice.service;

import com.mybuz.invoice.dto.InvoiceDTO;
import com.mybuz.invoice.dto.InvoiceLineItemDTO;
import com.mybuz.invoice.dto.PaymentDTO;
import com.mybuz.invoice.model.Invoice;
import com.mybuz.invoice.model.InvoiceLineItem;
import com.mybuz.invoice.model.Payment;
import com.mybuz.invoice.repository.InvoiceLineItemRepository;
import com.mybuz.invoice.repository.InvoiceRepository;
import com.mybuz.invoice.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class InvoiceService {
    
    @Autowired
    private InvoiceRepository invoiceRepository;
    
    @Autowired
    private InvoiceLineItemRepository lineItemRepository;
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    public List<InvoiceDTO> findAll() {
        return invoiceRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<InvoiceDTO> findById(UUID id) {
        return invoiceRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }
    
    public Optional<InvoiceDTO> findByInvoiceNumber(String invoiceNumber) {
        return invoiceRepository.findByInvoiceNumberAndDeletedAtIsNull(invoiceNumber)
                .map(this::convertToDTO);
    }
    
    public List<InvoiceDTO> findByAccountId(UUID accountId) {
        return invoiceRepository.findByAccountId(accountId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<InvoiceDTO> findByContactId(UUID contactId) {
        return invoiceRepository.findByContactId(contactId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<InvoiceDTO> findByQuoteId(UUID quoteId) {
        return invoiceRepository.findByQuoteId(quoteId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<InvoiceDTO> search(String searchTerm) {
        return invoiceRepository.searchInvoices(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<InvoiceDTO> findByStatus(String status) {
        return invoiceRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<InvoiceDTO> findOverdueInvoices() {
        return invoiceRepository.findOverdueInvoices(LocalDate.now()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public InvoiceDTO create(InvoiceDTO invoiceDTO) {
        Invoice invoice = convertToEntity(invoiceDTO);
        Invoice savedInvoice = invoiceRepository.save(invoice);
        
        // Save line items
        if (invoiceDTO.getLineItems() != null && !invoiceDTO.getLineItems().isEmpty()) {
            List<InvoiceLineItem> lineItems = invoiceDTO.getLineItems().stream()
                    .map(dto -> convertLineItemToEntity(dto, invoice.getId()))
                    .collect(Collectors.toList());
            lineItemRepository.saveAll(lineItems);
            calculateTotals(savedInvoice.getId());
        }
        
        return convertToDTO(savedInvoice);
    }
    
    public Optional<InvoiceDTO> update(UUID id, InvoiceDTO invoiceDTO) {
        return invoiceRepository.findByIdAndDeletedAtIsNull(id).map(invoice -> {
            updateEntityFromDTO(invoice, invoiceDTO);
            invoice = invoiceRepository.save(invoice);
            
            // Update line items
            if (invoiceDTO.getLineItems() != null) {
                lineItemRepository.deleteByInvoiceId(id);
                List<InvoiceLineItem> lineItems = invoiceDTO.getLineItems().stream()
                        .map(dto -> convertLineItemToEntity(dto, id))
                        .collect(Collectors.toList());
                lineItemRepository.saveAll(lineItems);
                calculateTotals(id);
            }
            
            invoice = invoiceRepository.findById(id).orElse(invoice);
            updateInvoiceStatus(invoice);
            return convertToDTO(invoice);
        });
    }
    
    public boolean delete(UUID id) {
        return invoiceRepository.findByIdAndDeletedAtIsNull(id).map(invoice -> {
            invoice.setDeletedAt(LocalDateTime.now());
            invoiceRepository.save(invoice);
            return true;
        }).orElse(false);
    }
    
    public PaymentDTO addPayment(UUID invoiceId, PaymentDTO paymentDTO) {
        Optional<Invoice> invoiceOpt = invoiceRepository.findById(invoiceId);
        if (invoiceOpt.isEmpty()) {
            throw new RuntimeException("Invoice not found");
        }
        
        Payment payment = new Payment();
        payment.setInvoiceId(invoiceId);
        payment.setAmount(paymentDTO.getAmount());
        payment.setPaymentDate(paymentDTO.getPaymentDate() != null ? paymentDTO.getPaymentDate() : LocalDate.now());
        payment.setPaymentMethod(paymentDTO.getPaymentMethod());
        payment.setReferenceNumber(paymentDTO.getReferenceNumber());
        payment.setNotes(paymentDTO.getNotes());
        
        payment = paymentRepository.save(payment);
        
        // Update invoice paid amount and status
        updateInvoicePaymentStatus(invoiceId);
        
        return convertPaymentToDTO(payment);
    }
    
    private void calculateTotals(UUID invoiceId) {
        Optional<Invoice> invoiceOpt = invoiceRepository.findById(invoiceId);
        if (invoiceOpt.isPresent()) {
            Invoice invoice = invoiceOpt.get();
            List<InvoiceLineItem> lineItems = lineItemRepository.findByInvoiceId(invoiceId);
            
            BigDecimal subtotal = lineItems.stream()
                    .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal totalDiscount = lineItems.stream()
                    .map(item -> item.getDiscountAmount() != null ? item.getDiscountAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal totalTax = lineItems.stream()
                    .map(item -> item.getTaxAmount() != null ? item.getTaxAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal totalAmount = lineItems.stream()
                    .map(InvoiceLineItem::getLineTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            invoice.setSubtotal(subtotal);
            invoice.setDiscountAmount(totalDiscount);
            invoice.setTaxAmount(totalTax);
            invoice.setTotalAmount(totalAmount);
            invoice.setBalanceDue(totalAmount.subtract(invoice.getPaidAmount() != null ? invoice.getPaidAmount() : BigDecimal.ZERO));
            
            invoiceRepository.save(invoice);
        }
    }
    
    private void updateInvoicePaymentStatus(UUID invoiceId) {
        Optional<Invoice> invoiceOpt = invoiceRepository.findById(invoiceId);
        if (invoiceOpt.isPresent()) {
            Invoice invoice = invoiceOpt.get();
            BigDecimal totalPaid = paymentRepository.getTotalPaidByInvoiceId(invoiceId);
            if (totalPaid == null) {
                totalPaid = BigDecimal.ZERO;
            }
            
            invoice.setPaidAmount(totalPaid);
            invoice.setBalanceDue(invoice.getTotalAmount().subtract(totalPaid));
            
            // Update status based on payment
            if (totalPaid.compareTo(BigDecimal.ZERO) == 0) {
                if (invoice.getStatus().equals("Draft")) {
                    // Keep as Draft
                } else {
                    invoice.setStatus("Sent");
                }
            } else if (totalPaid.compareTo(invoice.getTotalAmount()) >= 0) {
                invoice.setStatus("Paid");
            } else {
                invoice.setStatus("Partially Paid");
            }
            
            invoiceRepository.save(invoice);
        }
    }
    
    private void updateInvoiceStatus(Invoice invoice) {
        if (invoice.getDueDate() != null && invoice.getDueDate().isBefore(LocalDate.now()) 
            && !invoice.getStatus().equals("Paid") && !invoice.getStatus().equals("Cancelled")) {
            invoice.setStatus("Overdue");
        }
    }
    
    private InvoiceDTO convertToDTO(Invoice invoice) {
        InvoiceDTO dto = new InvoiceDTO();
        dto.setId(invoice.getId().toString());
        dto.setInvoiceNumber(invoice.getInvoiceNumber());
        dto.setSubject(invoice.getSubject());
        dto.setDescription(invoice.getDescription());
        dto.setStatus(invoice.getStatus());
        dto.setInvoiceDate(invoice.getInvoiceDate());
        dto.setDueDate(invoice.getDueDate());
        dto.setSubtotal(invoice.getSubtotal());
        dto.setTaxAmount(invoice.getTaxAmount());
        dto.setDiscountAmount(invoice.getDiscountAmount());
        dto.setDiscountPercent(invoice.getDiscountPercent());
        dto.setTotalAmount(invoice.getTotalAmount());
        dto.setPaidAmount(invoice.getPaidAmount());
        dto.setBalanceDue(invoice.getBalanceDue());
        dto.setCurrencyId(invoice.getCurrencyId() != null ? invoice.getCurrencyId().toString() : null);
        dto.setTerms(invoice.getTerms());
        dto.setBillingAddress(invoice.getBillingAddress());
        dto.setShippingAddress(invoice.getShippingAddress());
        dto.setAccountId(invoice.getAccountId() != null ? invoice.getAccountId().toString() : null);
        dto.setContactId(invoice.getContactId() != null ? invoice.getContactId().toString() : null);
        dto.setOpportunityId(invoice.getOpportunityId() != null ? invoice.getOpportunityId().toString() : null);
        dto.setQuoteId(invoice.getQuoteId() != null ? invoice.getQuoteId().toString() : null);
        dto.setAssignedUserId(invoice.getAssignedUserId() != null ? invoice.getAssignedUserId().toString() : null);
        
        // Load line items
        List<InvoiceLineItemDTO> lineItems = lineItemRepository.findByInvoiceIdOrderBySortOrder(invoice.getId()).stream()
                .map(this::convertLineItemToDTO)
                .collect(Collectors.toList());
        dto.setLineItems(lineItems);
        
        // Load payments
        List<PaymentDTO> payments = paymentRepository.findByInvoiceId(invoice.getId()).stream()
                .map(this::convertPaymentToDTO)
                .collect(Collectors.toList());
        dto.setPayments(payments);
        
        dto.setCreatedAt(invoice.getCreatedAt());
        dto.setUpdatedAt(invoice.getUpdatedAt());
        return dto;
    }
    
    private Invoice convertToEntity(InvoiceDTO dto) {
        Invoice invoice = new Invoice();
        updateEntityFromDTO(invoice, dto);
        return invoice;
    }
    
    private void updateEntityFromDTO(Invoice invoice, InvoiceDTO dto) {
        if (dto.getSubject() != null) invoice.setSubject(dto.getSubject());
        if (dto.getDescription() != null) invoice.setDescription(dto.getDescription());
        if (dto.getStatus() != null) invoice.setStatus(dto.getStatus());
        if (dto.getInvoiceDate() != null) invoice.setInvoiceDate(dto.getInvoiceDate());
        if (dto.getDueDate() != null) invoice.setDueDate(dto.getDueDate());
        if (dto.getDiscountPercent() != null) invoice.setDiscountPercent(dto.getDiscountPercent());
        if (dto.getCurrencyId() != null) invoice.setCurrencyId(UUID.fromString(dto.getCurrencyId()));
        if (dto.getTerms() != null) invoice.setTerms(dto.getTerms());
        if (dto.getBillingAddress() != null) invoice.setBillingAddress(dto.getBillingAddress());
        if (dto.getShippingAddress() != null) invoice.setShippingAddress(dto.getShippingAddress());
        if (dto.getAccountId() != null) invoice.setAccountId(UUID.fromString(dto.getAccountId()));
        if (dto.getContactId() != null) invoice.setContactId(UUID.fromString(dto.getContactId()));
        if (dto.getOpportunityId() != null) invoice.setOpportunityId(UUID.fromString(dto.getOpportunityId()));
        if (dto.getQuoteId() != null) invoice.setQuoteId(UUID.fromString(dto.getQuoteId()));
        if (dto.getAssignedUserId() != null) invoice.setAssignedUserId(UUID.fromString(dto.getAssignedUserId()));
    }
    
    private InvoiceLineItemDTO convertLineItemToDTO(InvoiceLineItem item) {
        InvoiceLineItemDTO dto = new InvoiceLineItemDTO();
        dto.setId(item.getId().toString());
        dto.setProductId(item.getProductId() != null ? item.getProductId().toString() : null);
        dto.setProductName(item.getProductName());
        dto.setProductCode(item.getProductCode());
        dto.setDescription(item.getDescription());
        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setDiscountPercent(item.getDiscountPercent());
        dto.setDiscountAmount(item.getDiscountAmount());
        dto.setTaxRate(item.getTaxRate());
        dto.setTaxAmount(item.getTaxAmount());
        dto.setLineTotal(item.getLineTotal());
        dto.setSortOrder(item.getSortOrder());
        return dto;
    }
    
    private InvoiceLineItem convertLineItemToEntity(InvoiceLineItemDTO dto, UUID invoiceId) {
        InvoiceLineItem item = new InvoiceLineItem();
        item.setInvoiceId(invoiceId);
        if (dto.getProductId() != null) item.setProductId(UUID.fromString(dto.getProductId()));
        if (dto.getProductName() != null) item.setProductName(dto.getProductName());
        if (dto.getProductCode() != null) item.setProductCode(dto.getProductCode());
        if (dto.getDescription() != null) item.setDescription(dto.getDescription());
        if (dto.getQuantity() != null) item.setQuantity(dto.getQuantity());
        if (dto.getUnitPrice() != null) item.setUnitPrice(dto.getUnitPrice());
        if (dto.getDiscountPercent() != null) item.setDiscountPercent(dto.getDiscountPercent());
        if (dto.getDiscountAmount() != null) item.setDiscountAmount(dto.getDiscountAmount());
        if (dto.getTaxRate() != null) item.setTaxRate(dto.getTaxRate());
        if (dto.getTaxAmount() != null) item.setTaxAmount(dto.getTaxAmount());
        if (dto.getSortOrder() != null) item.setSortOrder(dto.getSortOrder());
        return item;
    }
    
    private PaymentDTO convertPaymentToDTO(Payment payment) {
        PaymentDTO dto = new PaymentDTO();
        dto.setId(payment.getId().toString());
        dto.setInvoiceId(payment.getInvoiceId().toString());
        dto.setPaymentNumber(payment.getPaymentNumber());
        dto.setAmount(payment.getAmount());
        dto.setPaymentDate(payment.getPaymentDate());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setReferenceNumber(payment.getReferenceNumber());
        dto.setNotes(payment.getNotes());
        dto.setCreatedAt(payment.getCreatedAt());
        return dto;
    }
}

