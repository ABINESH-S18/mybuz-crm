package com.mybuz.quotetocash.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class ConvertQuoteToOrderRequest {
    
    @NotNull
    private UUID quoteId;
    
    private String shippingMethod;
    
    private String paymentMethod;
    
    private String terms;
    
    private Boolean copyLineItems = true;
    
    // Getters and Setters
    public UUID getQuoteId() {
        return quoteId;
    }
    
    public void setQuoteId(UUID quoteId) {
        this.quoteId = quoteId;
    }
    
    public String getShippingMethod() {
        return shippingMethod;
    }
    
    public void setShippingMethod(String shippingMethod) {
        this.shippingMethod = shippingMethod;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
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

