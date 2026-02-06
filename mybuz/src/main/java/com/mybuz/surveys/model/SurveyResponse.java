package com.mybuz.surveys.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "survey_responses", indexes = {
    @Index(name = "idx_responses_survey", columnList = "survey_id"),
    @Index(name = "idx_responses_respondent", columnList = "respondent_id"),
    @Index(name = "idx_responses_date", columnList = "submitted_at")
})
public class SurveyResponse {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotNull
    @Column(name = "survey_id", nullable = false)
    private UUID surveyId;
    
    @Column(name = "respondent_id", length = 255)
    private String respondentId; // Null if anonymous
    
    @Column(name = "respondent_email", length = 255)
    private String respondentEmail;
    
    @Column(name = "respondent_name", length = 500)
    private String respondentName;
    
    @Column(name = "ip_address", length = 50)
    private String ipAddress;
    
    @Column(name = "user_agent", length = 500)
    private String userAgent;
    
    @Column(name = "is_complete", nullable = false)
    private Boolean isComplete = false;
    
    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;
    
    @Column(name = "started_at")
    private LocalDateTime startedAt;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (startedAt == null) {
            startedAt = LocalDateTime.now();
        }
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public UUID getSurveyId() {
        return surveyId;
    }
    
    public void setSurveyId(UUID surveyId) {
        this.surveyId = surveyId;
    }
    
    public String getRespondentId() {
        return respondentId;
    }
    
    public void setRespondentId(String respondentId) {
        this.respondentId = respondentId;
    }
    
    public String getRespondentEmail() {
        return respondentEmail;
    }
    
    public void setRespondentEmail(String respondentEmail) {
        this.respondentEmail = respondentEmail;
    }
    
    public String getRespondentName() {
        return respondentName;
    }
    
    public void setRespondentName(String respondentName) {
        this.respondentName = respondentName;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
    
    public String getUserAgent() {
        return userAgent;
    }
    
    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }
    
    public Boolean getIsComplete() {
        return isComplete;
    }
    
    public void setIsComplete(Boolean isComplete) {
        this.isComplete = isComplete;
        if (isComplete && submittedAt == null) {
            submittedAt = LocalDateTime.now();
        }
    }
    
    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }
    
    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }
    
    public LocalDateTime getStartedAt() {
        return startedAt;
    }
    
    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

