package com.mybuz.duplicate.dto;

import java.util.List;

public class DuplicateCheckResponse {
    private Boolean hasDuplicates;
    private List<DuplicateSuggestionDTO> suggestions;
    private Integer totalMatches;
    
    // Getters and Setters
    public Boolean getHasDuplicates() {
        return hasDuplicates;
    }
    
    public void setHasDuplicates(Boolean hasDuplicates) {
        this.hasDuplicates = hasDuplicates;
    }
    
    public List<DuplicateSuggestionDTO> getSuggestions() {
        return suggestions;
    }
    
    public void setSuggestions(List<DuplicateSuggestionDTO> suggestions) {
        this.suggestions = suggestions;
    }
    
    public Integer getTotalMatches() {
        return totalMatches;
    }
    
    public void setTotalMatches(Integer totalMatches) {
        this.totalMatches = totalMatches;
    }
}

