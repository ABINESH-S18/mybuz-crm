package com.mybuz.contact.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "contacts")
public class Contact {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Size(max = 255)
    @Column(name = "first_name", nullable = false)
    private String firstName;
    
    @NotBlank
    @Size(max = 255)
    @Column(name = "last_name", nullable = false)
    private String lastName;
    
    @Column(name = "salutation", length = 10)
    private String salutation;
    
    @Column(name = "title", length = 100)
    private String title;
    
    @Column(name = "department", length = 100)
    private String department;
    
    @Column(name = "account_id")
    private UUID accountId;
    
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
    
    @Column(name = "alt_address_street", length = 500)
    private String altAddressStreet;
    
    @Column(name = "alt_address_city", length = 100)
    private String altAddressCity;
    
    @Column(name = "alt_address_state", length = 100)
    private String altAddressState;
    
    @Column(name = "alt_address_postalcode", length = 20)
    private String altAddressPostalcode;
    
    @Column(name = "alt_address_country", length = 100)
    private String altAddressCountry;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "lead_source", length = 100)
    private String leadSource;
    
    @Column(name = "birthdate")
    private LocalDate birthdate;
    
    @Column(name = "assistant", length = 100)
    private String assistant;
    
    @Column(name = "assistant_phone", length = 50)
    private String assistantPhone;
    
    @Column(name = "reports_to_id")
    private UUID reportsToId;
    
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
    
    public UUID getAccountId() {
        return accountId;
    }
    
    public void setAccountId(UUID accountId) {
        this.accountId = accountId;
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
    
    public String getAltAddressStreet() {
        return altAddressStreet;
    }
    
    public void setAltAddressStreet(String altAddressStreet) {
        this.altAddressStreet = altAddressStreet;
    }
    
    public String getAltAddressCity() {
        return altAddressCity;
    }
    
    public void setAltAddressCity(String altAddressCity) {
        this.altAddressCity = altAddressCity;
    }
    
    public String getAltAddressState() {
        return altAddressState;
    }
    
    public void setAltAddressState(String altAddressState) {
        this.altAddressState = altAddressState;
    }
    
    public String getAltAddressPostalcode() {
        return altAddressPostalcode;
    }
    
    public void setAltAddressPostalcode(String altAddressPostalcode) {
        this.altAddressPostalcode = altAddressPostalcode;
    }
    
    public String getAltAddressCountry() {
        return altAddressCountry;
    }
    
    public void setAltAddressCountry(String altAddressCountry) {
        this.altAddressCountry = altAddressCountry;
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
    
    public LocalDate getBirthdate() {
        return birthdate;
    }
    
    public void setBirthdate(LocalDate birthdate) {
        this.birthdate = birthdate;
    }
    
    public String getAssistant() {
        return assistant;
    }
    
    public void setAssistant(String assistant) {
        this.assistant = assistant;
    }
    
    public String getAssistantPhone() {
        return assistantPhone;
    }
    
    public void setAssistantPhone(String assistantPhone) {
        this.assistantPhone = assistantPhone;
    }
    
    public UUID getReportsToId() {
        return reportsToId;
    }
    
    public void setReportsToId(UUID reportsToId) {
        this.reportsToId = reportsToId;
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

