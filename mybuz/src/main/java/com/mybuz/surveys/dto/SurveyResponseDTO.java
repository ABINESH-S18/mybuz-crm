package com.mybuz.surveys.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class SurveyResponseDTO {
    private UUID id;
    
    @NotNull
    private UUID surveyId;
    
    private String respondentId;
    private String respondentEmail;
    private String respondentName;
    private Boolean isComplete = false;
    private LocalDateTime submittedAt;
    private LocalDateTime startedAt;
    private LocalDateTime createdAt;
    
    // Transient fields
    private List<AnswerDTO> answers;
    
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
    
    public Boolean getIsComplete() {
        return isComplete;
    }
    
    public void setIsComplete(Boolean isComplete) {
        this.isComplete = isComplete;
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
    
    public List<AnswerDTO> getAnswers() {
        return answers;
    }
    
    public void setAnswers(List<AnswerDTO> answers) {
        this.answers = answers;
    }
}

