package com.mybuz.search.search.dto;

import java.util.List;
import java.util.Map;

public class SearchResponseDTO {
    private String query;
    private Integer totalResults;
    private List<SearchResultDTO> results;
    private Map<String, Integer> resultsByType;
    private Long searchTimeMs;
    
    // Getters and Setters
    public String getQuery() {
        return query;
    }
    
    public void setQuery(String query) {
        this.query = query;
    }
    
    public Integer getTotalResults() {
        return totalResults;
    }
    
    public void setTotalResults(Integer totalResults) {
        this.totalResults = totalResults;
    }
    
    public List<SearchResultDTO> getResults() {
        return results;
    }
    
    public void setResults(List<SearchResultDTO> results) {
        this.results = results;
    }
    
    public Map<String, Integer> getResultsByType() {
        return resultsByType;
    }
    
    public void setResultsByType(Map<String, Integer> resultsByType) {
        this.resultsByType = resultsByType;
    }
    
    public Long getSearchTimeMs() {
        return searchTimeMs;
    }
    
    public void setSearchTimeMs(Long searchTimeMs) {
        this.searchTimeMs = searchTimeMs;
    }
}

