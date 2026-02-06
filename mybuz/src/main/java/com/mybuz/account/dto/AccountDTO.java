package com.mybuz.account.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class AccountDTO {
    private String id;
    private String name;
    private String accountType;
    private String parentId;
    private String billingAddressStreet;
    private String billingAddressCity;
    private String billingAddressState;
    private String billingAddressPostalcode;
    private String billingAddressCountry;
    private String shippingAddressStreet;
    private String shippingAddressCity;
    private String shippingAddressState;
    private String shippingAddressPostalcode;
    private String shippingAddressCountry;
    private String phoneOffice;
    private String phoneAlternate;
    private String website;
    private String email1;
    private String email2;
    private String description;
    private String industry;
    private BigDecimal annualRevenue;
    private Integer employees;
    private String sicCode;
    private String tickerSymbol;
    private String ownership;
    private String rating;
    private String assignedUserId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getAccountType() {
        return accountType;
    }
    
    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }
    
    public String getParentId() {
        return parentId;
    }
    
    public void setParentId(String parentId) {
        this.parentId = parentId;
    }
    
    public String getBillingAddressStreet() {
        return billingAddressStreet;
    }
    
    public void setBillingAddressStreet(String billingAddressStreet) {
        this.billingAddressStreet = billingAddressStreet;
    }
    
    public String getBillingAddressCity() {
        return billingAddressCity;
    }
    
    public void setBillingAddressCity(String billingAddressCity) {
        this.billingAddressCity = billingAddressCity;
    }
    
    public String getBillingAddressState() {
        return billingAddressState;
    }
    
    public void setBillingAddressState(String billingAddressState) {
        this.billingAddressState = billingAddressState;
    }
    
    public String getBillingAddressPostalcode() {
        return billingAddressPostalcode;
    }
    
    public void setBillingAddressPostalcode(String billingAddressPostalcode) {
        this.billingAddressPostalcode = billingAddressPostalcode;
    }
    
    public String getBillingAddressCountry() {
        return billingAddressCountry;
    }
    
    public void setBillingAddressCountry(String billingAddressCountry) {
        this.billingAddressCountry = billingAddressCountry;
    }
    
    public String getShippingAddressStreet() {
        return shippingAddressStreet;
    }
    
    public void setShippingAddressStreet(String shippingAddressStreet) {
        this.shippingAddressStreet = shippingAddressStreet;
    }
    
    public String getShippingAddressCity() {
        return shippingAddressCity;
    }
    
    public void setShippingAddressCity(String shippingAddressCity) {
        this.shippingAddressCity = shippingAddressCity;
    }
    
    public String getShippingAddressState() {
        return shippingAddressState;
    }
    
    public void setShippingAddressState(String shippingAddressState) {
        this.shippingAddressState = shippingAddressState;
    }
    
    public String getShippingAddressPostalcode() {
        return shippingAddressPostalcode;
    }
    
    public void setShippingAddressPostalcode(String shippingAddressPostalcode) {
        this.shippingAddressPostalcode = shippingAddressPostalcode;
    }
    
    public String getShippingAddressCountry() {
        return shippingAddressCountry;
    }
    
    public void setShippingAddressCountry(String shippingAddressCountry) {
        this.shippingAddressCountry = shippingAddressCountry;
    }
    
    public String getPhoneOffice() {
        return phoneOffice;
    }
    
    public void setPhoneOffice(String phoneOffice) {
        this.phoneOffice = phoneOffice;
    }
    
    public String getPhoneAlternate() {
        return phoneAlternate;
    }
    
    public void setPhoneAlternate(String phoneAlternate) {
        this.phoneAlternate = phoneAlternate;
    }
    
    public String getWebsite() {
        return website;
    }
    
    public void setWebsite(String website) {
        this.website = website;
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
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getIndustry() {
        return industry;
    }
    
    public void setIndustry(String industry) {
        this.industry = industry;
    }
    
    public BigDecimal getAnnualRevenue() {
        return annualRevenue;
    }
    
    public void setAnnualRevenue(BigDecimal annualRevenue) {
        this.annualRevenue = annualRevenue;
    }
    
    public Integer getEmployees() {
        return employees;
    }
    
    public void setEmployees(Integer employees) {
        this.employees = employees;
    }
    
    public String getSicCode() {
        return sicCode;
    }
    
    public void setSicCode(String sicCode) {
        this.sicCode = sicCode;
    }
    
    public String getTickerSymbol() {
        return tickerSymbol;
    }
    
    public void setTickerSymbol(String tickerSymbol) {
        this.tickerSymbol = tickerSymbol;
    }
    
    public String getOwnership() {
        return ownership;
    }
    
    public void setOwnership(String ownership) {
        this.ownership = ownership;
    }
    
    public String getRating() {
        return rating;
    }
    
    public void setRating(String rating) {
        this.rating = rating;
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
}

