package com.mybuz.businesshours.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalTime;
import java.util.UUID;

public class BusinessHoursDTO {
    private UUID id;
    private String entityType;
    private String entityId;
    
    @NotBlank
    private String name;
    
    private String description;
    
    @NotBlank
    private String timezone = "UTC";
    
    private LocalTime mondayStart;
    private LocalTime mondayEnd;
    private LocalTime tuesdayStart;
    private LocalTime tuesdayEnd;
    private LocalTime wednesdayStart;
    private LocalTime wednesdayEnd;
    private LocalTime thursdayStart;
    private LocalTime thursdayEnd;
    private LocalTime fridayStart;
    private LocalTime fridayEnd;
    private LocalTime saturdayStart;
    private LocalTime saturdayEnd;
    private LocalTime sundayStart;
    private LocalTime sundayEnd;
    
    private Boolean isActive = true;
    private Boolean isDefault = false;
    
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
}

