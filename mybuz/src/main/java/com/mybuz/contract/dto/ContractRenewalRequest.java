package com.mybuz.contract.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class ContractRenewalRequest {
    
    @NotNull
    private LocalDate newStartDate;
    
    @NotNull
    private LocalDate newEndDate;
    
    private Integer renewalPeriodMonths;
    
    private Boolean autoRenew;
    
    private String notes;
    
    // Getters and Setters
    public LocalDate getNewStartDate() {
        return newStartDate;
    }
    
    public void setNewStartDate(LocalDate newStartDate) {
        this.newStartDate = newStartDate;
    }
    
    public LocalDate getNewEndDate() {
        return newEndDate;
    }
    
    public void setNewEndDate(LocalDate newEndDate) {
        this.newEndDate = newEndDate;
    }
    
    public Integer getRenewalPeriodMonths() {
        return renewalPeriodMonths;
    }
    
    public void setRenewalPeriodMonths(Integer renewalPeriodMonths) {
        this.renewalPeriodMonths = renewalPeriodMonths;
    }
    
    public Boolean getAutoRenew() {
        return autoRenew;
    }
    
    public void setAutoRenew(Boolean autoRenew) {
        this.autoRenew = autoRenew;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
}

