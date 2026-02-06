package com.mybuz.territory.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "territories")
public class Territory {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Size(max = 255)
    @Column(name = "name", nullable = false)
    private String name;
    
    @Size(max = 500)
    @Column(name = "description")
    private String description;
    
    @Column(name = "territory_type", length = 50)
    private String territoryType; // Geographic, Account-Based, Industry-Based, Custom
    
    @Column(name = "parent_territory_id")
    private UUID parentTerritoryId; // For hierarchical territories
    
    @Column(name = "status", length = 50, nullable = false)
    private String status; // Active, Inactive
    
    @Column(name = "region", length = 100)
    private String region; // North, South, East, West, etc.
    
    @Column(name = "country", length = 100)
    private String country;
    
    @Column(name = "state", length = 100)
    private String state;
    
    @Column(name = "city", length = 100)
    private String city;
    
    @Column(name = "postal_code", length = 50)
    private String postalCode;
    
    @Column(name = "industry", length = 100)
    private String industry; // For industry-based territories
    
    @Column(name = "quota", precision = 18, scale = 2)
    private java.math.BigDecimal quota;
    
    @Column(name = "assigned_user_id")
    private UUID assignedUserId; // Primary territory manager
    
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
    
    @OneToMany(mappedBy = "territory", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TerritoryAssignment> assignments;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "Active";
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
    
    public UUID getParentTerritoryId() {
        return parentTerritoryId;
    }
    
    public void setParentTerritoryId(UUID parentTerritoryId) {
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
    
    public java.math.BigDecimal getQuota() {
        return quota;
    }
    
    public void setQuota(java.math.BigDecimal quota) {
        this.quota = quota;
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
    
    public List<TerritoryAssignment> getAssignments() {
        return assignments;
    }
    
    public void setAssignments(List<TerritoryAssignment> assignments) {
        this.assignments = assignments;
    }
}

