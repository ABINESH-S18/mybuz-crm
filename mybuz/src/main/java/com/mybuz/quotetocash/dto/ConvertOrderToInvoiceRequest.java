package com.mybuz.quotetocash.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

public class ConvertOrderToInvoiceRequest {
    
    @NotNull
    private UUID orderId;
    
    private LocalDate invoiceDate;
    
    private LocalDate dueDate;
    
    private Integer paymentTerms; // Days
    
    private String terms;
    
    private Boolean copyLineItems = true;
    
    // Getters and Setters
    public UUID getOrderId() {
        return orderId;
    }
    
    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }
    
    public LocalDate getInvoiceDate() {
        return invoiceDate;
    }
    
    public void setInvoiceDate(LocalDate invoiceDate) {
        this.invoiceDate = invoiceDate;
    }
    
    public LocalDate getDueDate() {
        return dueDate;
    }
    
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
    
    public Integer getPaymentTerms() {
        return paymentTerms;
    }
    
    public void setPaymentTerms(Integer paymentTerms) {
        this.paymentTerms = paymentTerms;
    }
    
    public String getTerms() {
        return terms;
    }
    
    public void setTerms(String terms) {
        this.terms = terms;
    }
    
    public Boolean getCopyLineItems() {
        return copyLineItems;
    }
    
    public void setCopyLineItems(Boolean copyLineItems) {
        this.copyLineItems = copyLineItems;
    }
}

