package com.mybuz.surveys.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class AnswerDTO {
    private UUID id;
    
    @NotNull
    private UUID responseId;
    
    @NotNull
    private UUID questionId;
    
    private String answerText;
    private Object answerValue; // For structured answers
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public UUID getResponseId() {
        return responseId;
    }
    
    public void setResponseId(UUID responseId) {
        this.responseId = responseId;
    }
    
    public UUID getQuestionId() {
        return questionId;
    }
    
    public void setQuestionId(UUID questionId) {
        this.questionId = questionId;
    }
    
    public String getAnswerText() {
        return answerText;
    }
    
    public void setAnswerText(String answerText) {
        this.answerText = answerText;
    }
    
    public Object getAnswerValue() {
        return answerValue;
    }
    
    public void setAnswerValue(Object answerValue) {
        this.answerValue = answerValue;
    }
}

