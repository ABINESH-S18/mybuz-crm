package com.mybuz.reporting.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.reporting.dto.ReportDataDTO;
import com.mybuz.reporting.dto.ReportExecutionRequest;
import com.mybuz.reporting.model.Report;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class ReportDataService {
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private RestTemplate restTemplate;
    
    // This service would call entity services to fetch data
    // For now, it's a placeholder that would be implemented based on entity service integration
    
    public ReportDataDTO executeReport(Report report, ReportExecutionRequest request) {
        ReportDataDTO reportData = new ReportDataDTO();
        reportData.setReportId(report.getId().toString());
        reportData.setReportName(report.getReportName());
        
        try {
            // Parse query config
            Map<String, Object> queryConfig = objectMapper.readValue(
                report.getQueryConfig(), 
                new TypeReference<Map<String, Object>>() {}
            );
            
            // Build filter criteria
            Map<String, Object> filters = new HashMap<>();
            if (report.getFilterCriteria() != null) {
                filters = objectMapper.readValue(
                    report.getFilterCriteria(),
                    new TypeReference<Map<String, Object>>() {}
                );
            }
            
            // Merge with request filters
            if (request.getFilterCriteria() != null) {
                Map<String, Object> requestFilters = objectMapper.readValue(
                    request.getFilterCriteria(),
                    new TypeReference<Map<String, Object>>() {}
                );
                filters.putAll(requestFilters);
            }
            
            // Call entity service to fetch data
            String entityType = report.getEntityType();
            String serviceUrl = getServiceUrl(entityType);
            
            // Build request
            Map<String, Object> searchRequest = new HashMap<>();
            searchRequest.put("entityType", entityType);
            searchRequest.put("filters", filters);
            searchRequest.put("page", 0);
            searchRequest.put("size", 10000); // Large page size for reports
            
            // For now, return mock data structure
            // In production, this would call the actual entity service
            reportData.setColumns(extractColumns(queryConfig));
            reportData.setData(new ArrayList<>());
            reportData.setSummary(new HashMap<>());
            reportData.setTotalRecords(0L);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to execute report: " + e.getMessage(), e);
        }
        
        return reportData;
    }
    
    private List<String> extractColumns(Map<String, Object> queryConfig) {
        // Extract column names from query config
        @SuppressWarnings("unchecked")
        List<String> fields = (List<String>) queryConfig.get("fields");
        return fields != null ? fields : new ArrayList<>();
    }
    
    private String getServiceUrl(String entityType) {
        // Map entity type to service URL
        // This would use service discovery in production
        return "http://" + entityType.toLowerCase() + "-service/api/" + entityType.toLowerCase() + "s";
    }
}

