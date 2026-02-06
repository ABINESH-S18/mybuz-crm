package com.mybuz.contract.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ContractDTO {
    private String id;
    private String contractNumber;
    private String name;
    private String description;
    private String contractType;
    private String accountId;
    private String contactId;
    private String opportunityId;
    private String quoteId;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate renewalDate;
    private Boolean autoRenew;
    private Integer renewalPeriodMonths;
    private String status;
    private BigDecimal totalContractValue;
    private String currency;
    private String paymentTerms;
    private String billingFrequency;
    private String termsAndConditions;
    private String templateId;
    private Integer version;
    private String parentContractId;
    private String assignedTo;
    private String signedBy;
    private LocalDate signedDate;
    private Boolean expirationAlertSent;
    private Boolean renewalAlertSent;
    private Integer daysUntilExpiration;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Additional fields for display
    private String accountName;
    private String contactName;
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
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
    
    public String getAccountId() {
        return accountId;
    }
    
    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }
    
    public String getContactId() {
        return contactId;
    }
    
    public void setContactId(String contactId) {
        this.contactId = contactId;
    }
    
    public String getOpportunityId() {
        return opportunityId;
    }
    
    public void setOpportunityId(String opportunityId) {
        this.opportunityId = opportunityId;
    }
    
    public String getQuoteId() {
        return quoteId;
    }
    
    public void setQuoteId(String quoteId) {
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
    
    public String getTemplateId() {
        return templateId;
    }
    
    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }
    
    public Integer getVersion() {
        return version;
    }
    
    public void setVersion(Integer version) {
        this.version = version;
    }
    
    public String getParentContractId() {
        return parentContractId;
    }
    
    public void setParentContractId(String parentContractId) {
        this.parentContractId = parentContractId;
    }
    
    public String getAssignedTo() {
        return assignedTo;
    }
    
    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }
    
    public String getSignedBy() {
        return signedBy;
    }
    
    public void setSignedBy(String signedBy) {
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
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
    
    public String getUpdatedBy() {
        return updatedBy;
    }
    
    public void setUpdatedBy(String updatedBy) {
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
    
    public String getAccountName() {
        return accountName;
    }
    
    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }
    
    public String getContactName() {
        return contactName;
    }
    
    public void setContactName(String contactName) {
        this.contactName = contactName;
    }
}

