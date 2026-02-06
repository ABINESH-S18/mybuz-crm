package com.mybuz.opportunity.dto;

import java.util.List;

public class KanbanBoardDTO {
    private List<KanbanColumnDTO> columns;
    private Integer totalOpportunities;
    private Integer totalAmount;
    
    // Getters and Setters
    public List<KanbanColumnDTO> getColumns() {
        return columns;
    }
    
    public void setColumns(List<KanbanColumnDTO> columns) {
        this.columns = columns;
    }
    
    public Integer getTotalOpportunities() {
        return totalOpportunities;
    }
    
    public void setTotalOpportunities(Integer totalOpportunities) {
        this.totalOpportunities = totalOpportunities;
    }
    
    public Integer getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(Integer totalAmount) {
        this.totalAmount = totalAmount;
    }
}

