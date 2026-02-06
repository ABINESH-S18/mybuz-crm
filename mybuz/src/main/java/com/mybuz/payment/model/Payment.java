package com.mybuz.payment.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.GenericGenerator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "payments")
public class Payment {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotNull
    @Column(name = "payment_number", unique = true, nullable = false, length = 255)
    private String paymentNumber;
    
    @NotNull
    @Column(name = "invoice_id", nullable = false)
    private UUID invoiceId;
    
    @Column(name = "order_id")
    private UUID orderId;
    
    @Column(name = "account_id")
    private UUID accountId;
    
    @Column(name = "contact_id")
    private UUID contactId;
    
    @NotNull
    @Column(name = "amount", precision = 18, scale = 2, nullable = false)
    private BigDecimal amount;
    
    @Column(name = "currency_id")
    private UUID currencyId;
    
    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;
    
    @Column(name = "payment_method", length = 50)
    private String paymentMethod; // Cash, Check, Credit Card, Bank Transfer, PayPal, etc.
    
    @Column(name = "payment_type", length = 50)
    private String paymentType; // Full, Partial, Refund, Deposit
    
    @Column(name = "status", length = 50, nullable = false)
    private String status; // Pending, Processing, Completed, Failed, Refunded, Cancelled
    
    @Column(name = "reference_number", length = 255)
    private String referenceNumber; // Check number, transaction ID, etc.
    
    @Column(name = "bank_name", length = 255)
    private String bankName;
    
    @Column(name = "check_number", length = 100)
    private String checkNumber;
    
    @Column(name = "credit_card_last4", length = 4)
    private String creditCardLast4;
    
    @Column(name = "credit_card_type", length = 50)
    private String creditCardType;
    
    @Column(name = "transaction_id", length = 255)
    private String transactionId;
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    
    @Column(name = "assigned_user_id")
    private UUID assignedUserId;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "created_by")
    private UUID createdBy;
    
    @Column(name = "updated_by")
    private UUID updatedBy;
    
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "Pending";
        }
        if (paymentDate == null) {
            paymentDate = LocalDate.now();
        }
        if (paymentNumber == null || paymentNumber.isEmpty()) {
            paymentNumber = generatePaymentNumber();
        }
        if (paymentType == null) {
            paymentType = "Full";
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    private String generatePaymentNumber() {
        return "PAY-" + System.currentTimeMillis();
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getPaymentNumber() {
        return paymentNumber;
    }
    
    public void setPaymentNumber(String paymentNumber) {
        this.paymentNumber = paymentNumber;
    }
    
    public UUID getInvoiceId() {
        return invoiceId;
    }
    
    public void setInvoiceId(UUID invoiceId) {
        this.invoiceId = invoiceId;
    }
    
    public UUID getOrderId() {
        return orderId;
    }
    
    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }
    
    public UUID getAccountId() {
        return accountId;
    }
    
    public void setAccountId(UUID accountId) {
        this.accountId = accountId;
    }
    
    public UUID getContactId() {
        return contactId;
    }
    
    public void setContactId(UUID contactId) {
        this.contactId = contactId;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public UUID getCurrencyId() {
        return currencyId;
    }
    
    public void setCurrencyId(UUID currencyId) {
        this.currencyId = currencyId;
    }
    
    public LocalDate getPaymentDate() {
        return paymentDate;
    }
    
    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public String getPaymentType() {
        return paymentType;
    }
    
    public void setPaymentType(String paymentType) {
        this.paymentType = paymentType;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getReferenceNumber() {
        return referenceNumber;
    }
    
    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }
    
    public String getBankName() {
        return bankName;
    }
    
    public void setBankName(String bankName) {
        this.bankName = bankName;
    }
    
    public String getCheckNumber() {
        return checkNumber;
    }
    
    public void setCheckNumber(String checkNumber) {
        this.checkNumber = checkNumber;
    }
    
    public String getCreditCardLast4() {
        return creditCardLast4;
    }
    
    public void setCreditCardLast4(String creditCardLast4) {
        this.creditCardLast4 = creditCardLast4;
    }
    
    public String getCreditCardType() {
        return creditCardType;
    }
    
    public void setCreditCardType(String creditCardType) {
        this.creditCardType = creditCardType;
    }
    
    public String getTransactionId() {
        return transactionId;
    }
    
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public UUID getAssignedUserId() {
        return assignedUserId;
    }
    
    public void setAssignedUserId(UUID assignedUserId) {
        this.assignedUserId = assignedUserId;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public UUID getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(UUID createdBy) {
        this.createdBy = createdBy;
    }
    
    public UUID getUpdatedBy() {
        return updatedBy;
    }
    
    public void setUpdatedBy(UUID updatedBy) {
        this.updatedBy = updatedBy;
    }
    
    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }
    
    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
}

