package com.mybuz.activity.model;

import jakarta.persistence.*;
import java.time.Duration;
import java.util.List;

@Entity
@DiscriminatorValue("Meeting")
public class Meeting extends Activity {

    @Column(name = "location", length = 255)
    private String location;

    @Column(name = "meeting_type", length = 50)
    private String meetingType; // In Person, Phone, Video Conference, Other

    @Column(name = "duration")
    private Duration duration;

    @Column(name = "attendees", columnDefinition = "TEXT")
    private String attendees; // JSON or comma-separated list of attendee IDs

    @Column(name = "recurrence_pattern", length = 100)
    private String recurrencePattern; // Daily, Weekly, Monthly, Yearly

    // Getters and Setters
    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getMeetingType() {
        return meetingType;
    }

    public void setMeetingType(String meetingType) {
        this.meetingType = meetingType;
    }

    public Duration getDuration() {
        return duration;
    }

    public void setDuration(Duration duration) {
        this.duration = duration;
    }

    public String getAttendees() {
        return attendees;
    }

    public void setAttendees(String attendees) {
        this.attendees = attendees;
    }

    public String getRecurrencePattern() {
        return recurrencePattern;
    }

    public void setRecurrencePattern(String recurrencePattern) {
        this.recurrencePattern = recurrencePattern;
    }
}
