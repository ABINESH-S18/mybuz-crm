package com.mybuz.territory.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class TerritoryDTO {
    private String id;
    private String name;
    private String description;
    private String territoryType;
    private String parentTerritoryId;
    private String status;
    private String region;
    private String country;
    private String state;
    private String city;
    private String postalCode;
    private String industry;
    private BigDecimal quota;
    private String assignedUserId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<TerritoryAssignmentDTO> assignments;
    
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
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getTerritoryType() {
        return territoryType;
    }
    
    public void setTerritoryType(String territoryType) {
        this.territoryType = territoryType;
    }
    
    public String getParentTerritoryId() {
        return parentTerritoryId;
    }
    
    public void setParentTerritoryId(String parentTerritoryId) {
        this.parentTerritoryId = parentTerritoryId;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getRegion() {
        return region;
    }
    
    public void setRegion(String region) {
        this.region = region;
    }
    
    public String getCountry() {
        return country;
    }
    
    public void setCountry(String country) {
        this.country = country;
    }
    
    public String getState() {
        return state;
    }
    
    public void setState(String state) {
        this.state = state;
    }
    
    public String getCity() {
        return city;
    }
    
    public void setCity(String city) {
        this.city = city;
    }
    
    public String getPostalCode() {
        return postalCode;
    }
    
    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }
    
    public String getIndustry() {
        return industry;
    }
    
    public void setIndustry(String industry) {
        this.industry = industry;
    }
    
    public BigDecimal getQuota() {
        return quota;
    }
    
    public void setQuota(BigDecimal quota) {
        this.quota = quota;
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
    
    public List<TerritoryAssignmentDTO> getAssignments() {
        return assignments;
    }
    
    public void setAssignments(List<TerritoryAssignmentDTO> assignments) {
        this.assignments = assignments;
    }
}

