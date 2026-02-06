package com.mybuz.surveys.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.GenericGenerator;

import java.util.UUID;

@Entity
@Table(name = "survey_questions", indexes = {
    @Index(name = "idx_questions_survey", columnList = "survey_id"),
    @Index(name = "idx_questions_order", columnList = "survey_id, display_order")
})
public class Question {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotNull
    @Column(name = "survey_id", nullable = false)
    private UUID surveyId;
    
    @NotBlank
    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;
    
    @Column(name = "question_type", nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private QuestionType questionType;
    
    @Column(name = "is_required", nullable = false)
    private Boolean isRequired = false;
    
    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;
    
    @Column(name = "options", columnDefinition = "TEXT")
    private String options; // JSON array for multiple choice options
    
    @Column(name = "validation_rules", columnDefinition = "TEXT")
    private String validationRules; // JSON for validation rules
    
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
    
    public QuestionType getQuestionType() {
        return questionType;
    }
    
    public void setQuestionType(QuestionType questionType) {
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
    
    public String getOptions() {
        return options;
    }
    
    public void setOptions(String options) {
        this.options = options;
    }
    
    public String getValidationRules() {
        return validationRules;
    }
    
    public void setValidationRules(String validationRules) {
        this.validationRules = validationRules;
    }
    
    public enum QuestionType {
        TEXT, TEXTAREA, SINGLE_CHOICE, MULTIPLE_CHOICE, RATING, DATE, EMAIL, NUMBER, YES_NO
    }
}

