package com.mybuz.quotetocash.dto;

import java.util.UUID;

public class ConversionResponse {
    
    private UUID sourceId;
    private UUID targetId;
    private String sourceType; // Quote or Order
    private String targetType; // Order or Invoice
    private String status; // Success, Failed
    private String message;
    
    public ConversionResponse() {
    }
    
    public ConversionResponse(UUID sourceId, UUID targetId, String sourceType, String targetType, String status, String message) {
        this.sourceId = sourceId;
        this.targetId = targetId;
        this.sourceType = sourceType;
        this.targetType = targetType;
        this.status = status;
        this.message = message;
    }
    
    // Getters and Setters
    public UUID getSourceId() {
        return sourceId;
    }
    
    public void setSourceId(UUID sourceId) {
        this.sourceId = sourceId;
    }
    
    public UUID getTargetId() {
        return targetId;
    }
    
    public void setTargetId(UUID targetId) {
        this.targetId = targetId;
    }
    
    public String getSourceType() {
        return sourceType;
    }
    
    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }
    
    public String getTargetType() {
        return targetType;
    }
    
    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}

