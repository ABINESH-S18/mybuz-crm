package com.mybuz.search.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public class AdvancedSearchRequest {
    
    @NotBlank
    private String entityType;
    
    private List<SearchFilterDTO> filters;
    private String sortField;
    private String sortDirection = "ASC"; // ASC or DESC
    private Integer page = 0;
    private Integer size = 50;
    
    // Getters and Setters
    public String getEntityType() {
        return entityType;
    }
    
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }
    
    public List<SearchFilterDTO> getFilters() {
        return filters;
    }
    
    public void setFilters(List<SearchFilterDTO> filters) {
        this.filters = filters;
    }
    
    public String getSortField() {
        return sortField;
    }
    
    public void setSortField(String sortField) {
        this.sortField = sortField;
    }
    
    public String getSortDirection() {
        return sortDirection;
    }
    
    public void setSortDirection(String sortDirection) {
        this.sortDirection = sortDirection;
    }
    
    public Integer getPage() {
        return page;
    }
    
    public void setPage(Integer page) {
        this.page = page;
    }
    
    public Integer getSize() {
        return size;
    }
    
    public void setSize(Integer size) {
        this.size = size;
    }
}

