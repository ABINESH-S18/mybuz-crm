package com.mybuz.contract.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.GenericGenerator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "contracts")
public class Contract {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Column(name = "contract_number", nullable = false, unique = true, length = 100)
    private String contractNumber;
    
    @NotBlank
    @Column(name = "name", nullable = false, length = 255)
    private String name;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "contract_type", length = 50)
    private String contractType; // Service, Support, License, Maintenance, etc.
    
    @NotNull
    @Column(name = "account_id", nullable = false)
    private UUID accountId;
    
    @Column(name = "contact_id")
    private UUID contactId;
    
    @Column(name = "opportunity_id")
    private UUID opportunityId;
    
    @Column(name = "quote_id")
    private UUID quoteId;
    
    @NotNull
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    
    @NotNull
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;
    
    @Column(name = "renewal_date")
    private LocalDate renewalDate;
    
    @Column(name = "auto_renew", nullable = false)
    private Boolean autoRenew = false;
    
    @Column(name = "renewal_period_months")
    private Integer renewalPeriodMonths;
    
    @Column(name = "status", length = 50, nullable = false)
    private String status; // Draft, Active, Expired, Cancelled, Renewed
    
    @Column(name = "total_contract_value", precision = 19, scale = 2)
    private BigDecimal totalContractValue;
    
    @Column(name = "currency", length = 10)
    private String currency = "USD";
    
    @Column(name = "payment_terms", length = 100)
    private String paymentTerms;
    
    @Column(name = "billing_frequency", length = 50)
    private String billingFrequency; // Monthly, Quarterly, Annually, One-time
    
    @Column(name = "terms_and_conditions", columnDefinition = "TEXT")
    private String termsAndConditions;
    
    @Column(name = "template_id")
    private UUID templateId;
    
    @Column(name = "version", nullable = false)
    private Integer version = 1;
    
    @Column(name = "parent_contract_id")
    private UUID parentContractId; // For contract versioning
    
    @Column(name = "assigned_to")
    private UUID assignedTo;
    
    @Column(name = "signed_by")
    private UUID signedBy;
    
    @Column(name = "signed_date")
    private LocalDate signedDate;
    
    @Column(name = "expiration_alert_sent", nullable = false)
    private Boolean expirationAlertSent = false;
    
    @Column(name = "renewal_alert_sent", nullable = false)
    private Boolean renewalAlertSent = false;
    
    @Column(name = "days_until_expiration")
    private Integer daysUntilExpiration;
    
    @Column(name = "created_by")
    private UUID createdBy;
    
    @Column(name = "updated_by")
    private UUID updatedBy;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "Draft";
        }
        if (version == null) {
            version = 1;
        }
        calculateDaysUntilExpiration();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        calculateDaysUntilExpiration();
    }
    
    private void calculateDaysUntilExpiration() {
        if (endDate != null) {
            daysUntilExpiration = (int) java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), endDate);
        }
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getContractNumber() {
        return contractNumber;
    }
    
    public void setContractNumber(String contractNumber) {
        this.contractNumber = contractNumber;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getContractType() {
        return contractType;
    }
    
    public void setContractType(String contractType) {
        this.contractType = contractType;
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
    
    public UUID getOpportunityId() {
        return opportunityId;
    }
    
    public void setOpportunityId(UUID opportunityId) {
        this.opportunityId = opportunityId;
    }
    
    public UUID getQuoteId() {
        return quoteId;
    }
    
    public void setQuoteId(UUID quoteId) {
        this.quoteId = quoteId;
    }
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public LocalDate getRenewalDate() {
        return renewalDate;
    }
    
    public void setRenewalDate(LocalDate renewalDate) {
        this.renewalDate = renewalDate;
    }
    
    public Boolean getAutoRenew() {
        return autoRenew;
    }
    
    public void setAutoRenew(Boolean autoRenew) {
        this.autoRenew = autoRenew;
    }
    
    public Integer getRenewalPeriodMonths() {
        return renewalPeriodMonths;
    }
    
    public void setRenewalPeriodMonths(Integer renewalPeriodMonths) {
        this.renewalPeriodMonths = renewalPeriodMonths;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public BigDecimal getTotalContractValue() {
        return totalContractValue;
    }
    
    public void setTotalContractValue(BigDecimal totalContractValue) {
        this.totalContractValue = totalContractValue;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    public String getPaymentTerms() {
        return paymentTerms;
    }
    
    public void setPaymentTerms(String paymentTerms) {
        this.paymentTerms = paymentTerms;
    }
    
    public String getBillingFrequency() {
        return billingFrequency;
    }
    
    public void setBillingFrequency(String billingFrequency) {
        this.billingFrequency = billingFrequency;
    }
    
    public String getTermsAndConditions() {
        return termsAndConditions;
    }
    
    public void setTermsAndConditions(String termsAndConditions) {
        this.termsAndConditions = termsAndConditions;
    }
    
    public UUID getTemplateId() {
        return templateId;
    }
    
    public void setTemplateId(UUID templateId) {
        this.templateId = templateId;
    }
    
    public Integer getVersion() {
        return version;
    }
    
    public void setVersion(Integer version) {
        this.version = version;
    }
    
    public UUID getParentContractId() {
        return parentContractId;
    }
    
    public void setParentContractId(UUID parentContractId) {
        this.parentContractId = parentContractId;
    }
    
    public UUID getAssignedTo() {
        return assignedTo;
    }
    
    public void setAssignedTo(UUID assignedTo) {
        this.assignedTo = assignedTo;
    }
    
    public UUID getSignedBy() {
        return signedBy;
    }
    
    public void setSignedBy(UUID signedBy) {
        this.signedBy = signedBy;
    }
    
    public LocalDate getSignedDate() {
        return signedDate;
    }
    
    public void setSignedDate(LocalDate signedDate) {
        this.signedDate = signedDate;
    }
    
    public Boolean getExpirationAlertSent() {
        return expirationAlertSent;
    }
    
    public void setExpirationAlertSent(Boolean expirationAlertSent) {
        this.expirationAlertSent = expirationAlertSent;
    }
    
    public Boolean getRenewalAlertSent() {
        return renewalAlertSent;
    }
    
    public void setRenewalAlertSent(Boolean renewalAlertSent) {
        this.renewalAlertSent = renewalAlertSent;
    }
    
    public Integer getDaysUntilExpiration() {
        return daysUntilExpiration;
    }
    
    public void setDaysUntilExpiration(Integer daysUntilExpiration) {
        this.daysUntilExpiration = daysUntilExpiration;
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
    
    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }
    
    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }
}

