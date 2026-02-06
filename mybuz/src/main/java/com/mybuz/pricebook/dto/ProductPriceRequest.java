package com.mybuz.pricebook.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class ProductPriceRequest {
    
    @NotNull
    private UUID productId;
    
    private UUID priceBookId; // Optional - if not provided, uses default or account-specific
    
    private UUID accountId; // For account-specific pricing
    
    private UUID territoryId; // For territory-specific pricing
    
    private Integer quantity; // For quantity-based pricing
    
    // Getters and Setters
    public UUID getProductId() {
        return productId;
    }
    
    public void setProductId(UUID productId) {
        this.productId = productId;
    }
    
    public UUID getPriceBookId() {
        return priceBookId;
    }
    
    public void setPriceBookId(UUID priceBookId) {
        this.priceBookId = priceBookId;
    }
    
    public UUID getAccountId() {
        return accountId;
    }
    
    public void setAccountId(UUID accountId) {
        this.accountId = accountId;
    }
    
    public UUID getTerritoryId() {
        return territoryId;
    }
    
    public void setTerritoryId(UUID territoryId) {
        this.territoryId = territoryId;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}

