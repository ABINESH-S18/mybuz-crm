package com.mybuz.invoice.controller;

import com.mybuz.invoice.dto.InvoiceDTO;
import com.mybuz.invoice.dto.PaymentDTO;
import com.mybuz.invoice.service.InvoiceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/invoices")
//@CrossOrigin(origins = "*")
public class InvoiceController {
    
    @Autowired
    private InvoiceService invoiceService;
    
    @GetMapping
    public ResponseEntity<List<InvoiceDTO>> getAllInvoices(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status) {
        
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(invoiceService.search(search));
        }
        
        if (status != null && !status.isEmpty()) {
            return ResponseEntity.ok(invoiceService.findByStatus(status));
        }
        
        return ResponseEntity.ok(invoiceService.findAll());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<InvoiceDTO> getInvoiceById(@PathVariable UUID id) {
        return invoiceService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/number/{invoiceNumber}")
    public ResponseEntity<InvoiceDTO> getInvoiceByNumber(@PathVariable String invoiceNumber) {
        return invoiceService.findByInvoiceNumber(invoiceNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<InvoiceDTO>> getInvoicesByAccount(@PathVariable UUID accountId) {
        return ResponseEntity.ok(invoiceService.findByAccountId(accountId));
    }
    
    @GetMapping("/contact/{contactId}")
    public ResponseEntity<List<InvoiceDTO>> getInvoicesByContact(@PathVariable UUID contactId) {
        return ResponseEntity.ok(invoiceService.findByContactId(contactId));
    }
    
    @GetMapping("/quote/{quoteId}")
    public ResponseEntity<List<InvoiceDTO>> getInvoicesByQuote(@PathVariable UUID quoteId) {
        return ResponseEntity.ok(invoiceService.findByQuoteId(quoteId));
    }
    
    @GetMapping("/overdue")
    public ResponseEntity<List<InvoiceDTO>> getOverdueInvoices() {
        return ResponseEntity.ok(invoiceService.findOverdueInvoices());
    }
    
    @PostMapping
    public ResponseEntity<InvoiceDTO> createInvoice(@Valid @RequestBody InvoiceDTO invoiceDTO) {
        InvoiceDTO created = invoiceService.create(invoiceDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PostMapping("/{id}/payments")
    public ResponseEntity<PaymentDTO> addPayment(@PathVariable UUID id,
                                                   @Valid @RequestBody PaymentDTO paymentDTO) {
        PaymentDTO created = invoiceService.addPayment(id, paymentDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<InvoiceDTO> updateInvoice(@PathVariable UUID id,
                                                       @Valid @RequestBody InvoiceDTO invoiceDTO) {
        return invoiceService.update(id, invoiceDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInvoice(@PathVariable UUID id) {
        if (invoiceService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

