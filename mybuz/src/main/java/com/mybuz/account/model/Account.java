package com.mybuz.account.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.GenericGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "accounts")
public class Account {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Size(max = 255)
    @Column(name = "name", nullable = false)
    private String name;
    
    @Column(name = "account_type")
    private String accountType;
    
    @Column(name = "parent_id")
    private UUID parentId;
    
    @Column(name = "billing_address_street", length = 500)
    private String billingAddressStreet;
    
    @Column(name = "billing_address_city", length = 100)
    private String billingAddressCity;
    
    @Column(name = "billing_address_state", length = 100)
    private String billingAddressState;
    
    @Column(name = "billing_address_postalcode", length = 20)
    private String billingAddressPostalcode;
    
    @Column(name = "billing_address_country", length = 100)
    private String billingAddressCountry;
    
    @Column(name = "shipping_address_street", length = 500)
    private String shippingAddressStreet;
    
    @Column(name = "shipping_address_city", length = 100)
    private String shippingAddressCity;
    
    @Column(name = "shipping_address_state", length = 100)
    private String shippingAddressState;
    
    @Column(name = "shipping_address_postalcode", length = 20)
    private String shippingAddressPostalcode;
    
    @Column(name = "shipping_address_country", length = 100)
    private String shippingAddressCountry;
    
    @Column(name = "phone_office", length = 50)
    private String phoneOffice;
    
    @Column(name = "phone_alternate", length = 50)
    private String phoneAlternate;
    
    @Column(name = "website", length = 255)
    private String website;
    
    @Email
    @Column(name = "email1", length = 255)
    private String email1;
    
    @Email
    @Column(name = "email2", length = 255)
    private String email2;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "industry", length = 100)
    private String industry;
    
    @Column(name = "annual_revenue", precision = 18, scale = 2)
    private BigDecimal annualRevenue;
    
    @Column(name = "employees")
    private Integer employees;
    
    @Column(name = "sic_code", length = 10)
    private String sicCode;
    
    @Column(name = "ticker_symbol", length = 10)
    private String tickerSymbol;
    
    @Column(name = "ownership", length = 100)
    private String ownership;
    
    @Column(name = "rating", length = 50)
    private String rating;
    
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
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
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
    
    public UUID getParentId() {
        return parentId;
    }
    
    public void setParentId(UUID parentId) {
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
    
    public void setEmail2(String email2) {
        this.email2 = email2;
    }
}

