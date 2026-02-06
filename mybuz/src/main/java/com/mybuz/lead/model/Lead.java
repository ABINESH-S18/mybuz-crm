package com.mybuz.lead.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.GenericGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "leads")
public class Lead {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @Size(max = 255)
    @Column(name = "first_name")
    private String firstName;
    
    @Size(max = 255)
    @Column(name = "last_name")
    private String lastName;
    
    @Column(name = "salutation", length = 10)
    private String salutation;
    
    @Column(name = "title", length = 100)
    private String title;
    
    @Column(name = "department", length = 100)
    private String department;
    
    @Email
    @Column(name = "email1", length = 255)
    private String email1;
    
    @Email
    @Column(name = "email2", length = 255)
    private String email2;
    
    @Column(name = "phone_mobile", length = 50)
    private String phoneMobile;
    
    @Column(name = "phone_work", length = 50)
    private String phoneWork;
    
    @Column(name = "phone_home", length = 50)
    private String phoneHome;
    
    @Column(name = "phone_other", length = 50)
    private String phoneOther;
    
    @Column(name = "phone_fax", length = 50)
    private String phoneFax;
    
    @Column(name = "primary_address_street", length = 500)
    private String primaryAddressStreet;
    
    @Column(name = "primary_address_city", length = 100)
    private String primaryAddressCity;
    
    @Column(name = "primary_address_state", length = 100)
    private String primaryAddressState;
    
    @Column(name = "primary_address_postalcode", length = 20)
    private String primaryAddressPostalcode;
    
    @Column(name = "primary_address_country", length = 100)
    private String primaryAddressCountry;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @NotBlank
    @Column(name = "lead_source", nullable = false, length = 100)
    private String leadSource;
    
    @NotBlank
    @Column(name = "status", nullable = false, length = 100)
    private String status;
    
    @Column(name = "account_name", length = 255)
    private String accountName;
    
    @Column(name = "account_description", columnDefinition = "TEXT")
    private String accountDescription;
    
    @Column(name = "opportunity_name", length = 255)
    private String opportunityName;
    
    @Column(name = "opportunity_amount", precision = 18, scale = 2)
    private BigDecimal opportunityAmount;
    
    @Column(name = "converted", nullable = false)
    private Boolean converted = false;
    
    @Column(name = "converted_date")
    private LocalDateTime convertedDate;
    
    @Column(name = "converted_contact_id")
    private UUID convertedContactId;
    
    @Column(name = "converted_opportunity_id")
    private UUID convertedOpportunityId;
    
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
            status = "New";
        }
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
    
    public UUID getConvertedContactId() {
        return convertedContactId;
    }
    
    public void setConvertedContactId(UUID convertedContactId) {
        this.convertedContactId = convertedContactId;
    }
    
    public UUID getConvertedOpportunityId() {
        return convertedOpportunityId;
    }
    
    public void setConvertedOpportunityId(UUID convertedOpportunityId) {
        this.convertedOpportunityId = convertedOpportunityId;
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
    
    // Helper method to get full name
    public String getFullName() {
        return (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "").trim();
    }
}

