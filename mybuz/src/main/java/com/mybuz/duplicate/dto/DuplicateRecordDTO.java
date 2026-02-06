package com.mybuz.duplicate.dto;

import java.time.LocalDateTime;

public class DuplicateRecordDTO {
    private String id;
    private String moduleName;
    private String primaryRecordId;
    private String duplicateRecordId;
    private String ruleId;
    private Double similarityScore;
    private String matchFields;
    private String status;
    private String mergedInto;
    private String detectedBy;
    private String resolvedBy;
    private LocalDateTime detectedAt;
    private LocalDateTime resolvedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Additional fields for display
    private Object primaryRecord;
    private Object duplicateRecord;
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getModuleName() {
        return moduleName;
    }
    
    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }
    
    public String getPrimaryRecordId() {
        return primaryRecordId;
    }
    
    public void setPrimaryRecordId(String primaryRecordId) {
        this.primaryRecordId = primaryRecordId;
    }
    
    public String getDuplicateRecordId() {
        return duplicateRecordId;
    }
    
    public void setDuplicateRecordId(String duplicateRecordId) {
        this.duplicateRecordId = duplicateRecordId;
    }
    
    public String getRuleId() {
        return ruleId;
    }
    
    public void setRuleId(String ruleId) {
        this.ruleId = ruleId;
    }
    
    public Double getSimilarityScore() {
        return similarityScore;
    }
    
    public void setSimilarityScore(Double similarityScore) {
        this.similarityScore = similarityScore;
    }
    
    public String getMatchFields() {
        return matchFields;
    }
    
    public void setMatchFields(String matchFields) {
        this.matchFields = matchFields;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getMergedInto() {
        return mergedInto;
    }
    
    public void setMergedInto(String mergedInto) {
        this.mergedInto = mergedInto;
    }
    
    public String getDetectedBy() {
        return detectedBy;
    }
    
    public void setDetectedBy(String detectedBy) {
        this.detectedBy = detectedBy;
    }
    
    public String getResolvedBy() {
        return resolvedBy;
    }
    
    public void setResolvedBy(String resolvedBy) {
        this.resolvedBy = resolvedBy;
    }
    
    public LocalDateTime getDetectedAt() {
        return detectedAt;
    }
    
    public void setDetectedAt(LocalDateTime detectedAt) {
        this.detectedAt = detectedAt;
    }
    
    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }
    
    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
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
    
    public Object getPrimaryRecord() {
        return primaryRecord;
    }
    
    public void setPrimaryRecord(Object primaryRecord) {
        this.primaryRecord = primaryRecord;
    }
    
    public Object getDuplicateRecord() {
        return duplicateRecord;
    }
    
    public void setDuplicateRecord(Object duplicateRecord) {
        this.duplicateRecord = duplicateRecord;
    }
}

