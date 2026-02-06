package com.mybuz.surveys.dto;

import com.mybuz.surveys.model.Survey;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class SurveyDTO {
    private UUID id;
    
    @NotBlank
    private String title;
    
    private String description;
    private Survey.SurveyStatus status;
    private Boolean isAnonymous;
    private Boolean allowMultipleResponses;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String thankYouMessage;
    private String redirectUrl;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Transient fields
    private List<QuestionDTO> questions;
    private Long responseCount;
    private Long completeResponseCount;
    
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
    
    public Survey.SurveyStatus getStatus() {
        return status;
    }
    
    public void setStatus(Survey.SurveyStatus status) {
        this.status = status;
    }
    
    public Boolean getIsAnonymous() {
        return isAnonymous;
    }
    
    public void setIsAnonymous(Boolean isAnonymous) {
        this.isAnonymous = isAnonymous;
    }
    
    public Boolean getAllowMultipleResponses() {
        return allowMultipleResponses;
    }
    
    public void setAllowMultipleResponses(Boolean allowMultipleResponses) {
        this.allowMultipleResponses = allowMultipleResponses;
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
    
    public String getThankYouMessage() {
        return thankYouMessage;
    }
    
    public void setThankYouMessage(String thankYouMessage) {
        this.thankYouMessage = thankYouMessage;
    }
    
    public String getRedirectUrl() {
        return redirectUrl;
    }
    
    public void setRedirectUrl(String redirectUrl) {
        this.redirectUrl = redirectUrl;
    }
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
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
    
    public List<QuestionDTO> getQuestions() {
        return questions;
    }
    
    public void setQuestions(List<QuestionDTO> questions) {
        this.questions = questions;
    }
    
    public Long getResponseCount() {
        return responseCount;
    }
    
    public void setResponseCount(Long responseCount) {
        this.responseCount = responseCount;
    }
    
    public Long getCompleteResponseCount() {
        return completeResponseCount;
    }
    
    public void setCompleteResponseCount(Long completeResponseCount) {
        this.completeResponseCount = completeResponseCount;
    }
}

