package com.mybuz.calendar.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "events")
public class Event {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotBlank
    @Size(max = 255)
    @Column(name = "title", nullable = false)
    private String title;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @NotNull
    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;
    
    @NotNull
    @Column(name = "end_date", nullable = false)
    private LocalDateTime endDate;
    
    @Column(name = "all_day", nullable = false)
    private Boolean allDay = false;
    
    @Column(name = "location", length = 255)
    private String location;
    
    @Column(name = "event_type", length = 50)
    private String eventType; // Meeting, Appointment, Call, Task, Other
    
    @Column(name = "status", length = 50)
    private String status; // Scheduled, Confirmed, Cancelled, Completed
    
    @Column(name = "reminder_minutes")
    private Integer reminderMinutes; // Minutes before event
    
    @Column(name = "reminder_sent", nullable = false)
    private Boolean reminderSent = false;
    
    @Column(name = "recurring", nullable = false)
    private Boolean recurring = false;
    
    @Column(name = "recurrence_pattern", length = 100)
    private String recurrencePattern; // Daily, Weekly, Monthly, Yearly
    
    @Column(name = "recurrence_end_date")
    private LocalDateTime recurrenceEndDate;
    
    @Column(name = "parent_event_id")
    private UUID parentEventId; // For recurring events
    
    @Column(name = "organizer_id")
    private UUID organizerId;
    
    @Column(name = "related_module", length = 50)
    private String relatedModule; // Account, Contact, Lead, Opportunity, Case, Activity
    
    @Column(name = "related_id")
    private UUID relatedId;
    
    @Column(name = "attendees", columnDefinition = "TEXT")
    private String attendees; // JSON or comma-separated list of attendee IDs
    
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
            status = "Scheduled";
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
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public LocalDateTime getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }
    
    public LocalDateTime getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }
    
    public Boolean getAllDay() {
        return allDay;
    }
    
    public void setAllDay(Boolean allDay) {
        this.allDay = allDay;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public String getEventType() {
        return eventType;
    }
    
    public void setEventType(String eventType) {
        this.eventType = eventType;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Integer getReminderMinutes() {
        return reminderMinutes;
    }
    
    public void setReminderMinutes(Integer reminderMinutes) {
        this.reminderMinutes = reminderMinutes;
    }
    
    public Boolean getReminderSent() {
        return reminderSent;
    }
    
    public void setReminderSent(Boolean reminderSent) {
        this.reminderSent = reminderSent;
    }
    
    public Boolean getRecurring() {
        return recurring;
    }
    
    public void setRecurring(Boolean recurring) {
        this.recurring = recurring;
    }
    
    public String getRecurrencePattern() {
        return recurrencePattern;
    }
    
    public void setRecurrencePattern(String recurrencePattern) {
        this.recurrencePattern = recurrencePattern;
    }
    
    public LocalDateTime getRecurrenceEndDate() {
        return recurrenceEndDate;
    }
    
    public void setRecurrenceEndDate(LocalDateTime recurrenceEndDate) {
        this.recurrenceEndDate = recurrenceEndDate;
    }
    
    public UUID getParentEventId() {
        return parentEventId;
    }
    
    public void setParentEventId(UUID parentEventId) {
        this.parentEventId = parentEventId;
    }
    
    public UUID getOrganizerId() {
        return organizerId;
    }
    
    public void setOrganizerId(UUID organizerId) {
        this.organizerId = organizerId;
    }
    
    public String getRelatedModule() {
        return relatedModule;
    }
    
    public void setRelatedModule(String relatedModule) {
        this.relatedModule = relatedModule;
    }
    
    public UUID getRelatedId() {
        return relatedId;
    }
    
    public void setRelatedId(UUID relatedId) {
        this.relatedId = relatedId;
    }
    
    public String getAttendees() {
        return attendees;
    }
    
    public void setAttendees(String attendees) {
        this.attendees = attendees;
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
}

