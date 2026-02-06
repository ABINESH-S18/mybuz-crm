package com.mybuz.duplicate.model;

import jakarta.persistence.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "duplicate_records")
public class DuplicateRecord {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @Column(name = "module_name", nullable = false, length = 50)
    private String moduleName;
    
    @Column(name = "primary_record_id", nullable = false)
    private UUID primaryRecordId;
    
    @Column(name = "duplicate_record_id", nullable = false)
    private UUID duplicateRecordId;
    
    @Column(name = "rule_id")
    private UUID ruleId;
    
    @Column(name = "similarity_score")
    private Double similarityScore;
    
    @Column(name = "match_fields", columnDefinition = "TEXT")
    private String matchFields; // JSON object with matched fields
    
    @Column(name = "status", length = 50)
    private String status; // Pending, Merged, Ignored, NotDuplicate
    
    @Column(name = "merged_into")
    private UUID mergedInto; // ID of record that was kept after merge
    
    @Column(name = "detected_by")
    private UUID detectedBy;
    
    @Column(name = "resolved_by")
    private UUID resolvedBy;
    
    @Column(name = "detected_at", nullable = false)
    private LocalDateTime detectedAt;
    
    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (detectedAt == null) {
            detectedAt = LocalDateTime.now();
        }
        if (status == null) {
            status = "Pending";
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getModuleName() {
        return moduleName;
    }
    
    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }
    
    public UUID getPrimaryRecordId() {
        return primaryRecordId;
    }
    
    public void setPrimaryRecordId(UUID primaryRecordId) {
        this.primaryRecordId = primaryRecordId;
    }
    
    public UUID getDuplicateRecordId() {
        return duplicateRecordId;
    }
    
    public void setDuplicateRecordId(UUID duplicateRecordId) {
        this.duplicateRecordId = duplicateRecordId;
    }
    
    public UUID getRuleId() {
        return ruleId;
    }
    
    public void setRuleId(UUID ruleId) {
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
    
    public UUID getMergedInto() {
        return mergedInto;
    }
    
    public void setMergedInto(UUID mergedInto) {
        this.mergedInto = mergedInto;
    }
    
    public UUID getDetectedBy() {
        return detectedBy;
    }
    
    public void setDetectedBy(UUID detectedBy) {
        this.detectedBy = detectedBy;
    }
    
    public UUID getResolvedBy() {
        return resolvedBy;
    }
    
    public void setResolvedBy(UUID resolvedBy) {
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
}

