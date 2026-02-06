package com.mybuz.surveys.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.GenericGenerator;

import java.util.UUID;

@Entity
@Table(name = "survey_answers", indexes = {
    @Index(name = "idx_answers_response", columnList = "response_id"),
    @Index(name = "idx_answers_question", columnList = "question_id")
})
public class Answer {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @NotNull
    @Column(name = "response_id", nullable = false)
    private UUID responseId;
    
    @NotNull
    @Column(name = "question_id", nullable = false)
    private UUID questionId;
    
    @Column(name = "answer_text", columnDefinition = "TEXT")
    private String answerText;
    
    @Column(name = "answer_value", columnDefinition = "TEXT")
    private String answerValue; // For structured answers (JSON)
    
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
    
    public String getAnswerValue() {
        return answerValue;
    }
    
    public void setAnswerValue(String answerValue) {
        this.answerValue = answerValue;
    }
}

