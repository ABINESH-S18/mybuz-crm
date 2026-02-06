package com.mybuz.lead.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class LeadDTO {
    private String id;
    private String firstName;
    private String lastName;
    private String salutation;
    private String title;
    private String department;
    private String email1;
    private String email2;
    private String phoneMobile;
    private String phoneWork;
    private String phoneHome;
    private String phoneOther;
    private String phoneFax;
    private String primaryAddressStreet;
    private String primaryAddressCity;
    private String primaryAddressState;
    private String primaryAddressPostalcode;
    private String primaryAddressCountry;
    private String description;
    private String leadSource;
    private String status;
    private String accountName;
    private String accountDescription;
    private String opportunityName;
    private BigDecimal opportunityAmount;
    private Boolean converted;
    private LocalDateTime convertedDate;
    private String convertedContactId;
    private String convertedOpportunityId;
    private String assignedUserId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String fullName; // Computed field
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public String getSalutation() {
        return salutation;
    }
    
    public void setSalutation(String salutation) {
        this.salutation = salutation;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDepartment() {
        return department;
    }
    
    public void setDepartment(String department) {
        this.department = department;
    }
    
    public String getEmail1() {
        return email1;
    }
    
    public void setEmail1(String email1) {
        this.email1 = email1;
    }
    
    public String getEmail2() {
        return email2;
    }
    
    public void setEmail2(String email2) {
        this.email2 = email2;
    }
    
    public String getPhoneMobile() {
        return phoneMobile;
    }
    
    public void setPhoneMobile(String phoneMobile) {
        this.phoneMobile = phoneMobile;
    }
    
    public String getPhoneWork() {
        return phoneWork;
    }
    
    public void setPhoneWork(String phoneWork) {
        this.phoneWork = phoneWork;
    }
    
    public String getPhoneHome() {
        return phoneHome;
    }
    
    public void setPhoneHome(String phoneHome) {
        this.phoneHome = phoneHome;
    }
    
    public String getPhoneOther() {
        return phoneOther;
    }
    
    public void setPhoneOther(String phoneOther) {
        this.phoneOther = phoneOther;
    }
    
    public String getPhoneFax() {
        return phoneFax;
    }
    
    public void setPhoneFax(String phoneFax) {
        this.phoneFax = phoneFax;
    }
    
    public String getPrimaryAddressStreet() {
        return primaryAddressStreet;
    }
    
    public void setPrimaryAddressStreet(String primaryAddressStreet) {
        this.primaryAddressStreet = primaryAddressStreet;
    }
    
    public String getPrimaryAddressCity() {
        return primaryAddressCity;
    }
    
    public void setPrimaryAddressCity(String primaryAddressCity) {
        this.primaryAddressCity = primaryAddressCity;
    }
    
    public String getPrimaryAddressState() {
        return primaryAddressState;
    }
    
    public void setPrimaryAddressState(String primaryAddressState) {
        this.primaryAddressState = primaryAddressState;
    }
    
    public String getPrimaryAddressPostalcode() {
        return primaryAddressPostalcode;
    }
    
    public void setPrimaryAddressPostalcode(String primaryAddressPostalcode) {
        this.primaryAddressPostalcode = primaryAddressPostalcode;
    }
    
    public String getPrimaryAddressCountry() {
        return primaryAddressCountry;
    }
    
    public void setPrimaryAddressCountry(String primaryAddressCountry) {
        this.primaryAddressCountry = primaryAddressCountry;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getLeadSource() {
        return leadSource;
    }
    
    public void setLeadSource(String leadSource) {
        this.leadSource = leadSource;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getAccountName() {
        return accountName;
    }
    
    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }
    
    public String getAccountDescription() {
        return accountDescription;
    }
    
    public void setAccountDescription(String accountDescription) {
        this.accountDescription = accountDescription;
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
    
    public Boolean getConverted() {
        return converted;
    }
    
    public void setConverted(Boolean converted) {
        this.converted = converted;
    }
    
    public LocalDateTime getConvertedDate() {
        return convertedDate;
    }
    
    public void setConvertedDate(LocalDateTime convertedDate) {
        this.convertedDate = convertedDate;
    }
    
    public String getConvertedContactId() {
        return convertedContactId;
    }
    
    public void setConvertedContactId(String convertedContactId) {
        this.convertedContactId = convertedContactId;
    }
    
    public String getConvertedOpportunityId() {
        return convertedOpportunityId;
    }
    
    public void setConvertedOpportunityId(String convertedOpportunityId) {
        this.convertedOpportunityId = convertedOpportunityId;
    }
    
    public String getAssignedUserId() {
        return assignedUserId;
    }
    
    public void setAssignedUserId(String assignedUserId) {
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
    
    public String getFullName() {
        return fullName != null ? fullName : (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "").trim();
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
}

