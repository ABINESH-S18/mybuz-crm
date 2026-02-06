package com.mybuz.report.dto;

import java.math.BigDecimal;
import java.util.Map;

public class DashboardStatsDTO {
    private Long totalAccounts;
    private Long totalContacts;
    private Long totalLeads;
    private Long totalOpportunities;
    private Long totalCases;
    private Long totalActivities;
    private BigDecimal totalOpportunityValue;
    private BigDecimal wonOpportunityValue;
    private Long openCases;
    private Long closedCases;
    private Map<String, Long> opportunitiesByStage;
    private Map<String, Long> casesByStatus;
    private Map<String, Long> activitiesByType;
    private Map<String, BigDecimal> revenueByMonth;
    
    // Getters and Setters
    public Long getTotalAccounts() {
        return totalAccounts;
    }
    
    public void setTotalAccounts(Long totalAccounts) {
        this.totalAccounts = totalAccounts;
    }
    
    public Long getTotalContacts() {
        return totalContacts;
    }
    
    public void setTotalContacts(Long totalContacts) {
        this.totalContacts = totalContacts;
    }
    
    public Long getTotalLeads() {
        return totalLeads;
    }
    
    public void setTotalLeads(Long totalLeads) {
        this.totalLeads = totalLeads;
    }
    
    public Long getTotalOpportunities() {
        return totalOpportunities;
    }
    
    public void setTotalOpportunities(Long totalOpportunities) {
        this.totalOpportunities = totalOpportunities;
    }
    
    public Long getTotalCases() {
        return totalCases;
    }
    
    public void setTotalCases(Long totalCases) {
        this.totalCases = totalCases;
    }
    
    public Long getTotalActivities() {
        return totalActivities;
    }
    
    public void setTotalActivities(Long totalActivities) {
        this.totalActivities = totalActivities;
    }
    
    public BigDecimal getTotalOpportunityValue() {
        return totalOpportunityValue;
    }
    
    public void setTotalOpportunityValue(BigDecimal totalOpportunityValue) {
        this.totalOpportunityValue = totalOpportunityValue;
    }
    
    public BigDecimal getWonOpportunityValue() {
        return wonOpportunityValue;
    }
    
    public void setWonOpportunityValue(BigDecimal wonOpportunityValue) {
        this.wonOpportunityValue = wonOpportunityValue;
    }
    
    public Long getOpenCases() {
        return openCases;
    }
    
    public void setOpenCases(Long openCases) {
        this.openCases = openCases;
    }
    
    public Long getClosedCases() {
        return closedCases;
    }
    
    public void setClosedCases(Long closedCases) {
        this.closedCases = closedCases;
    }
    
    public Map<String, Long> getOpportunitiesByStage() {
        return opportunitiesByStage;
    }
    
    public void setOpportunitiesByStage(Map<String, Long> opportunitiesByStage) {
        this.opportunitiesByStage = opportunitiesByStage;
    }
    
    public Map<String, Long> getCasesByStatus() {
        return casesByStatus;
    }
    
    public void setCasesByStatus(Map<String, Long> casesByStatus) {
        this.casesByStatus = casesByStatus;
    }
    
    public Map<String, Long> getActivitiesByType() {
        return activitiesByType;
    }
    
    public void setActivitiesByType(Map<String, Long> activitiesByType) {
        this.activitiesByType = activitiesByType;
    }
    
    public Map<String, BigDecimal> getRevenueByMonth() {
        return revenueByMonth;
    }
    
    public void setRevenueByMonth(Map<String, BigDecimal> revenueByMonth) {
        this.revenueByMonth = revenueByMonth;
    }
}

