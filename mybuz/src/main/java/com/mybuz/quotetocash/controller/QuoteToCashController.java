package com.mybuz.quotetocash.controller;

import com.mybuz.quotetocash.dto.ConvertOrderToInvoiceRequest;
import com.mybuz.quotetocash.dto.ConvertQuoteToOrderRequest;
import com.mybuz.quotetocash.dto.ConversionResponse;
import com.mybuz.quotetocash.service.QuoteToCashService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/quote-to-cash")
//@CrossOrigin(origins = "*")
public class QuoteToCashController {
    
    @Autowired
    private QuoteToCashService quoteToCashService;
    
    @PostMapping("/quote-to-order")
    public ResponseEntity<ConversionResponse> convertQuoteToOrder(
            @Valid @RequestBody ConvertQuoteToOrderRequest request) {
        ConversionResponse response = quoteToCashService.convertQuoteToOrder(request);
        
        if ("Success".equals(response.getStatus())) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @PostMapping("/order-to-invoice")
    public ResponseEntity<ConversionResponse> convertOrderToInvoice(
            @Valid @RequestBody ConvertOrderToInvoiceRequest request) {
        ConversionResponse response = quoteToCashService.convertOrderToInvoice(request);
        
        if ("Success".equals(response.getStatus())) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @PostMapping("/quote-to-invoice/{quoteId}")
    public ResponseEntity<ConversionResponse> convertQuoteToInvoice(
            @PathVariable UUID quoteId,
            @Valid @RequestBody ConvertOrderToInvoiceRequest invoiceRequest) {
        ConversionResponse response = quoteToCashService.convertQuoteToInvoice(quoteId, invoiceRequest);
        
        if ("Success".equals(response.getStatus())) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
}

