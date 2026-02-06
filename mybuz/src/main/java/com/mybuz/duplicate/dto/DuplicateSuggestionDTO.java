package com.mybuz.duplicate.dto;

import java.util.List;

public class DuplicateSuggestionDTO {
    private String recordId;
    private Object record;
    private Double similarityScore;
    private List<String> matchedFields;
    private String ruleId;
    private String ruleName;
    
    // Getters and Setters
    public String getRecordId() {
        return recordId;
    }
    
    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }
    
    public Object getRecord() {
        return record;
    }
    
    public void setRecord(Object record) {
        this.record = record;
    }
    
    public Double getSimilarityScore() {
        return similarityScore;
    }
    
    public void setSimilarityScore(Double similarityScore) {
        this.similarityScore = similarityScore;
    }
    
    public List<String> getMatchedFields() {
        return matchedFields;
    }
    
    public void setMatchedFields(List<String> matchedFields) {
        this.matchedFields = matchedFields;
    }
    
    public String getRuleId() {
        return ruleId;
    }
    
    public void setRuleId(String ruleId) {
        this.ruleId = ruleId;
    }
    
    public String getRuleName() {
        return ruleName;
    }
    
    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }
}

