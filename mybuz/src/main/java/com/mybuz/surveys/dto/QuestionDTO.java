package com.mybuz.surveys.dto;

import com.mybuz.surveys.model.Question;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public class QuestionDTO {
    private UUID id;
    
    @NotNull
    private UUID surveyId;
    
    @NotBlank
    private String questionText;
    
    @NotNull
    private Question.QuestionType questionType;
    
    private Boolean isRequired = false;
    private Integer displayOrder = 0;
    private List<String> options; // For multiple choice questions
    private Object validationRules; // JSON object
    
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
    
    public String getQuestionText() {
        return questionText;
    }
    
    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }
    
    public Question.QuestionType getQuestionType() {
        return questionType;
    }
    
    public void setQuestionType(Question.QuestionType questionType) {
        this.questionType = questionType;
    }
    
    public Boolean getIsRequired() {
        return isRequired;
    }
    
    public void setIsRequired(Boolean isRequired) {
        this.isRequired = isRequired;
    }
    
    public Integer getDisplayOrder() {
        return displayOrder;
    }
    
    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
    
    public List<String> getOptions() {
        return options;
    }
    
    public void setOptions(List<String> options) {
        this.options = options;
    }
    
    public Object getValidationRules() {
        return validationRules;
    }
    
    public void setValidationRules(Object validationRules) {
        this.validationRules = validationRules;
    }
}

