package com.mybuz.invoice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.GenericGenerator;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "invoice_line_items")
public class InvoiceLineItem {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotNull
    @Column(name = "invoice_id", nullable = false)
    private UUID invoiceId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", insertable = false, updatable = false)
    private Invoice invoice;
    
    @Column(name = "product_id")
    private UUID productId;
    
    @Column(name = "product_name", length = 255)
    private String productName;
    
    @Column(name = "product_code", length = 100)
    private String productCode;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @NotNull
    @Column(name = "quantity", nullable = false)
    private Integer quantity = 1;
    
    @NotNull
    @Column(name = "unit_price", precision = 18, scale = 2, nullable = false)
    private BigDecimal unitPrice;
    
    @Column(name = "discount_percent", precision = 5, scale = 2)
    private BigDecimal discountPercent;
    
    @Column(name = "discount_amount", precision = 18, scale = 2)
    private BigDecimal discountAmount;
    
    @Column(name = "tax_rate", precision = 5, scale = 2)
    private BigDecimal taxRate;
    
    @Column(name = "tax_amount", precision = 18, scale = 2)
    private BigDecimal taxAmount;
    
    @Column(name = "line_total", precision = 18, scale = 2, nullable = false)
    private BigDecimal lineTotal;
    
    @Column(name = "sort_order")
    private Integer sortOrder = 0;
    
    @PrePersist
    @PreUpdate
    protected void calculateTotals() {
        if (quantity != null && unitPrice != null) {
            BigDecimal baseAmount = unitPrice.multiply(BigDecimal.valueOf(quantity));
            
            // Calculate discount
            BigDecimal discount = BigDecimal.ZERO;
            if (discountPercent != null && discountPercent.compareTo(BigDecimal.ZERO) > 0) {
                discount = baseAmount.multiply(discountPercent).divide(BigDecimal.valueOf(100));
            } else if (discountAmount != null) {
                discount = discountAmount;
            }
            
            BigDecimal amountAfterDiscount = baseAmount.subtract(discount);
            
            // Calculate tax
            BigDecimal tax = BigDecimal.ZERO;
            if (taxRate != null && taxRate.compareTo(BigDecimal.ZERO) > 0) {
                tax = amountAfterDiscount.multiply(taxRate).divide(BigDecimal.valueOf(100));
            } else if (taxAmount != null) {
                tax = taxAmount;
            }
            
            this.lineTotal = amountAfterDiscount.add(tax);
            
            if (discountPercent == null && discountAmount == null) {
                this.discountAmount = discount;
            }
            if (taxRate == null && taxAmount == null) {
                this.taxAmount = tax;
            }
        }
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public UUID getInvoiceId() {
        return invoiceId;
    }
    
    public void setInvoiceId(UUID invoiceId) {
        this.invoiceId = invoiceId;
    }
    
    public Invoice getInvoice() {
        return invoice;
    }
    
    public void setInvoice(Invoice invoice) {
        this.invoice = invoice;
    }
    
    public UUID getProductId() {
        return productId;
    }
    
    public void setProductId(UUID productId) {
        this.productId = productId;
    }
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public String getProductCode() {
        return productCode;
    }
    
    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
    
    public BigDecimal getDiscountPercent() {
        return discountPercent;
    }
    
    public void setDiscountPercent(BigDecimal discountPercent) {
        this.discountPercent = discountPercent;
    }
    
    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }
    
    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }
    
    public BigDecimal getTaxRate() {
        return taxRate;
    }
    
    public void setTaxRate(BigDecimal taxRate) {
        this.taxRate = taxRate;
    }
    
    public BigDecimal getTaxAmount() {
        return taxAmount;
    }
    
    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
    }
    
    public BigDecimal getLineTotal() {
        return lineTotal;
    }
    
    public void setLineTotal(BigDecimal lineTotal) {
        this.lineTotal = lineTotal;
    }
    
    public Integer getSortOrder() {
        return sortOrder;
    }
    
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
}

