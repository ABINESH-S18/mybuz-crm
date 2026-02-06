package com.mybuz.lead.dto;

import java.math.BigDecimal;

public class LeadConversionRequest {
    private String accountId;
    private String accountName;
    private String opportunityName;
    private BigDecimal opportunityAmount;
    private Boolean createContact;
    private Boolean createOpportunity;
    
    public String getAccountId() {
        return accountId;
    }
    
    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }
    
    public String getAccountName() {
        return accountName;
    }
    
    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }
    
    public String getOpportunityName() {
        return opportunityName;
    }
    
    public void setOpportunityName(String opportunityName) {
        this.opportunityName = opportunityName;
    }
    
    public BigDecimal getOpportunityAmount() {
        return opportunityAmount;
    }
    
    public void setOpportunityAmount(BigDecimal opportunityAmount) {
        this.opportunityAmount = opportunityAmount;
    }
    
    public Boolean getCreateContact() {
        return createContact != null ? createContact : true;
    }
    
    public void setCreateContact(Boolean createContact) {
        this.createContact = createContact;
    }
    
    public Boolean getCreateOpportunity() {
        return createOpportunity != null ? createOpportunity : false;
    }
    
    public void setCreateOpportunity(Boolean createOpportunity) {
        this.createOpportunity = createOpportunity;
    }
}

