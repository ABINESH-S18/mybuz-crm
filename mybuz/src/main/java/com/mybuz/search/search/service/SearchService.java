package com.mybuz.search.search.service;

import com.mybuz.search.search.dto.SearchResultDTO;
import com.mybuz.search.search.dto.SearchResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Service
public class SearchService {
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    private WebClient.Builder webClientBuilder;
    
    @Value("${gateway.url:http://localhost:8080}")
    private String gatewayUrl;
    
    private final ExecutorService executorService = Executors.newFixedThreadPool(10);
    
    private final Map<String, SearchConfig> entityConfigs = Map.of(
        "Account", new SearchConfig("/api/accounts", "name", "account", "pi-building"),
        "Contact", new SearchConfig("/api/contacts", "firstName,lastName,email", "contact", "pi-user"),
        "Lead", new SearchConfig("/api/leads", "firstName,lastName,email,company", "lead", "pi-user-plus"),
        "Opportunity", new SearchConfig("/api/opportunities", "name", "opportunity", "pi-briefcase"),
        "Case", new SearchConfig("/api/cases", "subject,caseNumber", "case", "pi-inbox"),
        "Product", new SearchConfig("/api/products", "name,sku", "product", "pi-shopping-cart"),
        "Quote", new SearchConfig("/api/quotes", "quoteNumber", "quote", "pi-file"),
        "Invoice", new SearchConfig("/api/invoices", "invoiceNumber", "invoice", "pi-dollar"),
        "Campaign", new SearchConfig("/api/campaigns", "name", "campaign", "pi-megaphone")
    );
    
    public SearchResponseDTO search(String query, List<String> entityTypes, Integer limit) {
        long startTime = System.currentTimeMillis();
        
        if (query == null || query.trim().isEmpty()) {
            return createEmptyResponse(query, 0L);
        }
        
        String searchTerm = query.trim().toLowerCase();
        List<String> typesToSearch = entityTypes != null && !entityTypes.isEmpty() 
            ? entityTypes 
            : new ArrayList<>(entityConfigs.keySet());
        
        // Search all entities in parallel
        List<CompletableFuture<List<SearchResultDTO>>> futures = typesToSearch.stream()
            .filter(entityConfigs::containsKey)
            .map(entityType -> searchEntityAsync(entityType, searchTerm, limit))
            .collect(Collectors.toList());
        
        // Wait for all searches to complete
        List<SearchResultDTO> allResults = futures.stream()
            .map(CompletableFuture::join)
            .flatMap(List::stream)
            .sorted(Comparator.comparing(SearchResultDTO::getRelevanceScore).reversed())
            .limit(limit != null ? limit : 50)
            .collect(Collectors.toList());
        
        // Group results by type
        Map<String, Integer> resultsByType = allResults.stream()
            .collect(Collectors.groupingBy(
                SearchResultDTO::getEntityType,
                Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
            ));
        
        long searchTime = System.currentTimeMillis() - startTime;
        
        SearchResponseDTO response = new SearchResponseDTO();
        response.setQuery(query);
        response.setTotalResults(allResults.size());
        response.setResults(allResults);
        response.setResultsByType(resultsByType);
        response.setSearchTimeMs(searchTime);
        
        return response;
    }
    
    private CompletableFuture<List<SearchResultDTO>> searchEntityAsync(String entityType, String searchTerm, Integer limit) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return searchEntity(entityType, searchTerm, limit);
            } catch (Exception e) {
                // Log error but don't fail entire search
                return Collections.emptyList();
            }
        }, executorService);
    }
    
    private List<SearchResultDTO> searchEntity(String entityType, String searchTerm, Integer limit) {
        SearchConfig config = entityConfigs.get(entityType);
        if (config == null) {
            return Collections.emptyList();
        }
        
        try {
            // Call the entity service through gateway
            String url = gatewayUrl + config.getEndpoint() + "?search=" + searchTerm;
            if (limit != null) {
                url += "&size=" + limit;
            }
            
            ResponseEntity<List<Map<String, Object>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {}
            );
            
            List<Map<String, Object>> entities = response.getBody();
            if (entities == null || entities.isEmpty()) {
                return Collections.emptyList();
            }
            
            return entities.stream()
                .map(entity -> convertToSearchResult(entityType, entity, config, searchTerm))
                .filter(result -> result.getRelevanceScore() > 0)
                .sorted(Comparator.comparing(SearchResultDTO::getRelevanceScore).reversed())
                .limit(limit != null ? limit : 10)
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            // Return empty list on error
            return Collections.emptyList();
        }
    }
    
    private SearchResultDTO convertToSearchResult(String entityType, Map<String, Object> entity, 
                                                   SearchConfig config, String searchTerm) {
        SearchResultDTO result = new SearchResultDTO();
        result.setEntityType(entityType);
        result.setEntityId(getStringValue(entity, "id"));
        result.setIcon(config.getIcon());
        result.setUrl("/" + config.getUrlPath() + "/" + result.getEntityId());
        
        // Calculate relevance score and set title/description
        double score = calculateRelevanceScore(entity, config.getSearchFields(), searchTerm);
        result.setRelevanceScore(score);
        
        // Set title based on entity type
        String title = buildTitle(entityType, entity);
        result.setTitle(title);
        
        // Set description/subtitle
        String description = buildDescription(entityType, entity);
        result.setDescription(description);
        result.setSubtitle(buildSubtitle(entityType, entity));
        
        // Set metadata
        Map<String, Object> metadata = new HashMap<>(entity);
        result.setMetadata(metadata);
        
        return result;
    }
    
    private String buildTitle(String entityType, Map<String, Object> entity) {
        return switch (entityType) {
            case "Account" -> getStringValue(entity, "name");
            case "Contact" -> getStringValue(entity, "firstName") + " " + getStringValue(entity, "lastName");
            case "Lead" -> getStringValue(entity, "firstName") + " " + getStringValue(entity, "lastName");
            case "Opportunity" -> getStringValue(entity, "name");
            case "Case" -> getStringValue(entity, "subject");
            case "Product" -> getStringValue(entity, "name");
            case "Quote" -> getStringValue(entity, "quoteNumber");
            case "Invoice" -> getStringValue(entity, "invoiceNumber");
            case "Campaign" -> getStringValue(entity, "name");
            default -> getStringValue(entity, "name") != null ? getStringValue(entity, "name") : getStringValue(entity, "id");
        };
    }
    
    private String buildDescription(String entityType, Map<String, Object> entity) {
        return switch (entityType) {
            case "Account" -> getStringValue(entity, "industry") + " • " + getStringValue(entity, "city");
            case "Contact" -> getStringValue(entity, "email") + " • " + getStringValue(entity, "phone");
            case "Lead" -> getStringValue(entity, "company") + " • " + getStringValue(entity, "email");
            case "Opportunity" -> getStringValue(entity, "stage") + " • $" + getStringValue(entity, "amount");
            case "Case" -> getStringValue(entity, "caseNumber") + " • " + getStringValue(entity, "status");
            case "Product" -> getStringValue(entity, "sku") + " • $" + getStringValue(entity, "price");
            case "Quote" -> getStringValue(entity, "status") + " • $" + getStringValue(entity, "totalAmount");
            case "Invoice" -> getStringValue(entity, "status") + " • $" + getStringValue(entity, "totalAmount");
            case "Campaign" -> getStringValue(entity, "type") + " • " + getStringValue(entity, "status");
            default -> "";
        };
    }
    
    private String buildSubtitle(String entityType, Map<String, Object> entity) {
        return entityType + " • " + getStringValue(entity, "id");
    }
    
    private double calculateRelevanceScore(Map<String, Object> entity, String searchFields, String searchTerm) {
        if (searchTerm == null || searchTerm.isEmpty()) {
            return 0.0;
        }
        
        double score = 0.0;
        String[] fields = searchFields.split(",");
        
        for (String field : fields) {
            String value = getStringValue(entity, field.trim());
            if (value != null && !value.isEmpty()) {
                String lowerValue = value.toLowerCase();
                if (lowerValue.equals(searchTerm)) {
                    score += 10.0; // Exact match
                } else if (lowerValue.startsWith(searchTerm)) {
                    score += 5.0; // Starts with
                } else if (lowerValue.contains(searchTerm)) {
                    score += 2.0; // Contains
                }
            }
        }
        
        return score;
    }
    
    private String getStringValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return "";
        }
        return value.toString();
    }
    
    private SearchResponseDTO createEmptyResponse(String query, Long searchTime) {
        SearchResponseDTO response = new SearchResponseDTO();
        response.setQuery(query);
        response.setTotalResults(0);
        response.setResults(Collections.emptyList());
        response.setResultsByType(Collections.emptyMap());
        response.setSearchTimeMs(searchTime);
        return response;
    }
    
    // Inner class for entity search configuration
    private static class SearchConfig {
        private final String endpoint;
        private final String searchFields;
        private final String urlPath;
        private final String icon;
        
        public SearchConfig(String endpoint, String searchFields, String urlPath, String icon) {
            this.endpoint = endpoint;
            this.searchFields = searchFields;
            this.urlPath = urlPath;
            this.icon = icon;
        }
        
        public String getEndpoint() {
            return endpoint;
        }
        
        public String getSearchFields() {
            return searchFields;
        }
        
        public String getUrlPath() {
            return urlPath;
        }
        
        public String getIcon() {
            return icon;
        }
    }
}

