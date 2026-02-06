package com.mybuz.opportunity.dto;

import java.util.List;

public class KanbanColumnDTO {
    private String stage;
    private String label;
    private Integer order;
    private List<OpportunityDTO> opportunities;
    private Integer totalAmount;
    private Integer count;
    
    // Getters and Setters
    public String getStage() {
        return stage;
    }
    
    public void setStage(String stage) {
        this.stage = stage;
    }
    
    public String getLabel() {
        return label;
    }
    
    public void setLabel(String label) {
        this.label = label;
    }
    
    public Integer getOrder() {
        return order;
    }
    
    public void setOrder(Integer order) {
        this.order = order;
    }
    
    public List<OpportunityDTO> getOpportunities() {
        return opportunities;
    }
    
    public void setOpportunities(List<OpportunityDTO> opportunities) {
        this.opportunities = opportunities;
    }
    
    public Integer getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(Integer totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public Integer getCount() {
        return count;
    }
    
    public void setCount(Integer count) {
        this.count = count;
    }
}

