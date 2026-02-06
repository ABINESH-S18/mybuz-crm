package com.mybuz.businesshours.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.GenericGenerator;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "business_hours", indexes = {
    @Index(name = "idx_business_hours_entity", columnList = "entity_type, entity_id"),
    @Index(name = "idx_business_hours_active", columnList = "is_active")
})
public class BusinessHours {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @Column(name = "entity_type", length = 100)
    private String entityType; // GLOBAL, TEAM, USER, etc.
    
    @Column(name = "entity_id", length = 255)
    private String entityId; // ID of the entity (team ID, user ID, etc.)
    
    @NotBlank
    @Column(name = "name", nullable = false, length = 255)
    private String name;
    
    @Column(name = "description", length = 1000)
    private String description;
    
    @Column(name = "timezone", length = 100, nullable = false)
    private String timezone = "UTC";
    
    @Column(name = "monday_start")
    private LocalTime mondayStart;
    
    @Column(name = "monday_end")
    private LocalTime mondayEnd;
    
    @Column(name = "tuesday_start")
    private LocalTime tuesdayStart;
    
    @Column(name = "tuesday_end")
    private LocalTime tuesdayEnd;
    
    @Column(name = "wednesday_start")
    private LocalTime wednesdayStart;
    
    @Column(name = "wednesday_end")
    private LocalTime wednesdayEnd;
    
    @Column(name = "thursday_start")
    private LocalTime thursdayStart;
    
    @Column(name = "thursday_end")
    private LocalTime thursdayEnd;
    
    @Column(name = "friday_start")
    private LocalTime fridayStart;
    
    @Column(name = "friday_end")
    private LocalTime fridayEnd;
    
    @Column(name = "saturday_start")
    private LocalTime saturdayStart;
    
    @Column(name = "saturday_end")
    private LocalTime saturdayEnd;
    
    @Column(name = "sunday_start")
    private LocalTime sundayStart;
    
    @Column(name = "sunday_end")
    private LocalTime sundayEnd;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "is_default", nullable = false)
    private Boolean isDefault = false;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Helper method to get start time for a day
    public LocalTime getStartTime(DayOfWeek day) {
        return switch (day) {
            case MONDAY -> mondayStart;
            case TUESDAY -> tuesdayStart;
            case WEDNESDAY -> wednesdayStart;
            case THURSDAY -> thursdayStart;
            case FRIDAY -> fridayStart;
            case SATURDAY -> saturdayStart;
            case SUNDAY -> sundayStart;
        };
    }
    
    // Helper method to get end time for a day
    public LocalTime getEndTime(DayOfWeek day) {
        return switch (day) {
            case MONDAY -> mondayEnd;
            case TUESDAY -> tuesdayEnd;
            case WEDNESDAY -> wednesdayEnd;
            case THURSDAY -> thursdayEnd;
            case FRIDAY -> fridayEnd;
            case SATURDAY -> saturdayEnd;
            case SUNDAY -> sundayEnd;
        };
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public String getEntityId() {
        return entityId;
    }
    
    public void setEntityId(String entityId) {
        this.entityId = entityId;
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
    
    public String getTimezone() {
        return timezone;
    }
    
    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }
    
    public LocalTime getMondayStart() {
        return mondayStart;
    }
    
    public void setMondayStart(LocalTime mondayStart) {
        this.mondayStart = mondayStart;
    }
    
    public LocalTime getMondayEnd() {
        return mondayEnd;
    }
    
    public void setMondayEnd(LocalTime mondayEnd) {
        this.mondayEnd = mondayEnd;
    }
    
    public LocalTime getTuesdayStart() {
        return tuesdayStart;
    }
    
    public void setTuesdayStart(LocalTime tuesdayStart) {
        this.tuesdayStart = tuesdayStart;
    }
    
    public LocalTime getTuesdayEnd() {
        return tuesdayEnd;
    }
    
    public void setTuesdayEnd(LocalTime tuesdayEnd) {
        this.tuesdayEnd = tuesdayEnd;
    }
    
    public LocalTime getWednesdayStart() {
        return wednesdayStart;
    }
    
    public void setWednesdayStart(LocalTime wednesdayStart) {
        this.wednesdayStart = wednesdayStart;
    }
    
    public LocalTime getWednesdayEnd() {
        return wednesdayEnd;
    }
    
    public void setWednesdayEnd(LocalTime wednesdayEnd) {
        this.wednesdayEnd = wednesdayEnd;
    }
    
    public LocalTime getThursdayStart() {
        return thursdayStart;
    }
    
    public void setThursdayStart(LocalTime thursdayStart) {
        this.thursdayStart = thursdayStart;
    }
    
    public LocalTime getThursdayEnd() {
        return thursdayEnd;
    }
    
    public void setThursdayEnd(LocalTime thursdayEnd) {
        this.thursdayEnd = thursdayEnd;
    }
    
    public LocalTime getFridayStart() {
        return fridayStart;
    }
    
    public void setFridayStart(LocalTime fridayStart) {
        this.fridayStart = fridayStart;
    }
    
    public LocalTime getFridayEnd() {
        return fridayEnd;
    }
    
    public void setFridayEnd(LocalTime fridayEnd) {
        this.fridayEnd = fridayEnd;
    }
    
    public LocalTime getSaturdayStart() {
        return saturdayStart;
    }
    
    public void setSaturdayStart(LocalTime saturdayStart) {
        this.saturdayStart = saturdayStart;
    }
    
    public LocalTime getSaturdayEnd() {
        return saturdayEnd;
    }
    
    public void setSaturdayEnd(LocalTime saturdayEnd) {
        this.saturdayEnd = saturdayEnd;
    }
    
    public LocalTime getSundayStart() {
        return sundayStart;
    }
    
    public void setSundayStart(LocalTime sundayStart) {
        this.sundayStart = sundayStart;
    }
    
    public LocalTime getSundayEnd() {
        return sundayEnd;
    }
    
    public void setSundayEnd(LocalTime sundayEnd) {
        this.sundayEnd = sundayEnd;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public Boolean getIsDefault() {
        return isDefault;
    }
    
    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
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

