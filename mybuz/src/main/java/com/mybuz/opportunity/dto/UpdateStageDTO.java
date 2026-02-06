package com.mybuz.opportunity.dto;

public class UpdateStageDTO {
    private String salesStage;
    private Integer probability;
    
    // Getters and Setters
    public String getSalesStage() {
        return salesStage;
    }
    
    public void setSalesStage(String salesStage) {
        this.salesStage = salesStage;
    }
    
    public Integer getProbability() {
        return probability;
    }
    
    public void setProbability(Integer probability) {
        this.probability = probability;
    }
}

