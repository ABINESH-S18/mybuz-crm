package com.mybuz.contact.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ContactDTO {
    private String id;
    private String firstName;
    private String lastName;
    private String salutation;
    private String title;
    private String department;
    private String accountId;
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
    private String altAddressStreet;
    private String altAddressCity;
    private String altAddressState;
    private String altAddressPostalcode;
    private String altAddressCountry;
    private String description;
    private String leadSource;
    private LocalDate birthdate;
    private String assistant;
    private String assistantPhone;
    private String reportsToId;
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
    
    public String getAccountId() {
        return accountId;
    }
    
    public void setAccountId(String accountId) {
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
    
    public String getReportsToId() {
        return reportsToId;
    }
    
    public void setReportsToId(String reportsToId) {
        this.reportsToId = reportsToId;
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

