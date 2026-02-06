package com.mybuz.bulk.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.bulk.dto.*;
import com.mybuz.bulk.model.BulkOperation;
import com.mybuz.bulk.repository.BulkOperationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Transactional
public class BulkOperationService {
    
    @Autowired
    private BulkOperationRepository bulkOperationRepository;
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private static final String GATEWAY_URL = "http://gateway-service:8080";
    
    public List<BulkOperationDTO> getAllOperations(String moduleName, String status) {
        List<BulkOperation> operations;
        if (moduleName != null && status != null) {
            operations = bulkOperationRepository.findByModuleNameAndStatus(moduleName, status);
        } else if (moduleName != null) {
            operations = bulkOperationRepository.findByModuleName(moduleName);
        } else if (status != null) {
            operations = bulkOperationRepository.findByStatus(status);
        } else {
            operations = bulkOperationRepository.findAll();
        }
        
        return operations.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<BulkOperationDTO> getOperationById(UUID id) {
        return bulkOperationRepository.findById(id)
                .map(this::convertToDTO);
    }
    
    public BulkOperationPreviewDTO previewOperation(BulkOperationRequest request) {
        BulkOperationPreviewDTO preview = new BulkOperationPreviewDTO();
        
        try {
            // Get records based on criteria or selected IDs
            List<Map<String, Object>> records = getRecordsForOperation(request);
            
            preview.setTotalRecords(records.size());
            preview.setSampleRecords(records.stream().limit(5).collect(Collectors.toList()));
            preview.setPreviewChanges(request.getUpdateData());
            
            // Generate warnings
            List<String> warnings = new ArrayList<>();
            if (records.size() > 100) {
                warnings.add("Large operation: " + records.size() + " records will be affected");
            }
            if ("Delete".equals(request.getOperationType())) {
                warnings.add("This operation cannot be undone");
            }
            preview.setWarnings(warnings);
            
        } catch (Exception e) {
            preview.setWarnings(Arrays.asList("Error generating preview: " + e.getMessage()));
        }
        
        return preview;
    }
    
    public BulkOperationDTO executeOperation(BulkOperationRequest request, UUID userId) {
        BulkOperation operation = new BulkOperation();
        operation.setModuleName(request.getModuleName());
        operation.setOperationType(request.getOperationType());
        operation.setOperationName(request.getOperationName());
        operation.setDescription(request.getDescription());
        operation.setInitiatedBy(userId);
        operation.setStatus("Pending");
        
        try {
            // Serialize criteria and selected IDs
            if (request.getCriteria() != null) {
                operation.setCriteria(objectMapper.writeValueAsString(request.getCriteria()));
            }
            if (request.getSelectedIds() != null) {
                operation.setSelectedIds(objectMapper.writeValueAsString(request.getSelectedIds()));
            }
            if (request.getUpdateData() != null) {
                operation.setUpdateData(objectMapper.writeValueAsString(request.getUpdateData()));
            }
            
            // Get total records
            List<Map<String, Object>> records = getRecordsForOperation(request);
            operation.setTotalRecords(records.size());
            
            operation = bulkOperationRepository.save(operation);
            
            // Execute asynchronously
            executeOperationAsync(operation, records, request);
            
            return convertToDTO(operation);
        } catch (Exception e) {
            operation.setStatus("Failed");
            operation.setErrorMessage(e.getMessage());
            operation = bulkOperationRepository.save(operation);
            return convertToDTO(operation);
        }
    }
    
    @Async
    private void executeOperationAsync(BulkOperation operation, List<Map<String, Object>> records, BulkOperationRequest request) {
        operation.setStatus("Processing");
        operation.setStartedAt(LocalDateTime.now());
        operation.setProcessedRecords(0);
        operation.setSuccessfulRecords(0);
        operation.setFailedRecords(0);
        bulkOperationRepository.save(operation);
        
        List<Map<String, Object>> errorDetails = new ArrayList<>();
        
        try {
            String endpoint = getModuleEndpoint(operation.getModuleName());
            if (endpoint == null) {
                throw new IllegalArgumentException("Unsupported module: " + operation.getModuleName());
            }
            
            for (Map<String, Object> record : records) {
                try {
                    String recordId = record.get("id").toString();
                    
                    switch (operation.getOperationType()) {
                        case "Update":
                            updateRecord(endpoint, recordId, request.getUpdateData());
                            break;
                        case "Delete":
                            deleteRecord(endpoint, recordId);
                            break;
                        case "Assign":
                            assignRecord(endpoint, recordId, request.getUpdateData());
                            break;
                        case "StatusChange":
                            changeStatus(endpoint, recordId, request.getUpdateData());
                            break;
                        default:
                            throw new IllegalArgumentException("Unsupported operation type: " + operation.getOperationType());
                    }
                    
                    operation.setSuccessfulRecords(operation.getSuccessfulRecords() + 1);
                } catch (Exception e) {
                    operation.setFailedRecords(operation.getFailedRecords() + 1);
                    Map<String, Object> error = new HashMap<>();
                    error.put("recordId", record.get("id"));
                    error.put("error", e.getMessage());
                    errorDetails.add(error);
                }
                
                operation.setProcessedRecords(operation.getProcessedRecords() + 1);
                bulkOperationRepository.save(operation);
            }
            
            operation.setStatus("Completed");
            operation.setCompletedAt(LocalDateTime.now());
            if (!errorDetails.isEmpty()) {
                operation.setErrorDetails(objectMapper.writeValueAsString(errorDetails));
            }
            
        } catch (Exception e) {
            operation.setStatus("Failed");
            operation.setErrorMessage(e.getMessage());
            operation.setCompletedAt(LocalDateTime.now());
        }
        
        bulkOperationRepository.save(operation);
    }
    
    private void updateRecord(String endpoint, String recordId, Map<String, Object> updateData) {
        restTemplate.exchange(
            GATEWAY_URL + endpoint + "/" + recordId,
            HttpMethod.PUT,
            new HttpEntity<>(updateData, new HttpHeaders()),
            Map.class
        );
    }
    
    private void deleteRecord(String endpoint, String recordId) {
        restTemplate.exchange(
            GATEWAY_URL + endpoint + "/" + recordId,
            HttpMethod.DELETE,
            new HttpEntity<>(new HttpHeaders()),
            Void.class
        );
    }
    
    private void assignRecord(String endpoint, String recordId, Map<String, Object> assignData) {
        Map<String, Object> updateData = new HashMap<>(assignData);
        updateRecord(endpoint, recordId, updateData);
    }
    
    private void changeStatus(String endpoint, String recordId, Map<String, Object> statusData) {
        Map<String, Object> updateData = new HashMap<>(statusData);
        updateRecord(endpoint, recordId, updateData);
    }
    
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> getRecordsForOperation(BulkOperationRequest request) {
        try {
            String endpoint = getModuleEndpoint(request.getModuleName());
            if (endpoint == null) {
                return Collections.emptyList();
            }
            
            // If selected IDs are provided, fetch those specific records
            if (request.getSelectedIds() != null && !request.getSelectedIds().isEmpty()) {
                List<Map<String, Object>> records = new ArrayList<>();
                for (String id : request.getSelectedIds()) {
                    try {
                        ResponseEntity<Map> response = restTemplate.exchange(
                            GATEWAY_URL + endpoint + "/" + id,
                            HttpMethod.GET,
                            new HttpEntity<>(new HttpHeaders()),
                            Map.class
                        );
                        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                            records.add(response.getBody());
                        }
                    } catch (Exception e) {
                        // Skip failed records
                    }
                }
                return records;
            }
            
            // Otherwise, fetch all records (or filtered by criteria)
            ResponseEntity<List> response = restTemplate.exchange(
                GATEWAY_URL + endpoint,
                HttpMethod.GET,
                new HttpEntity<>(new HttpHeaders()),
                List.class
            );
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Collections.emptyList();
    }
    
    private String getModuleEndpoint(String moduleName) {
        switch (moduleName.toLowerCase()) {
            case "account":
                return "/api/accounts";
            case "contact":
                return "/api/contacts";
            case "lead":
                return "/api/leads";
            case "opportunity":
                return "/api/opportunities";
            case "case":
                return "/api/cases";
            default:
                return null;
        }
    }
    
    public boolean cancelOperation(UUID id) {
        return bulkOperationRepository.findByIdAndStatus(id, "Pending")
                .map(operation -> {
                    operation.setStatus("Cancelled");
                    bulkOperationRepository.save(operation);
                    return true;
                })
                .orElse(false);
    }
    
    private BulkOperationDTO convertToDTO(BulkOperation operation) {
        BulkOperationDTO dto = new BulkOperationDTO();
        dto.setId(operation.getId().toString());
        dto.setModuleName(operation.getModuleName());
        dto.setOperationType(operation.getOperationType());
        dto.setOperationName(operation.getOperationName());
        dto.setDescription(operation.getDescription());
        dto.setStatus(operation.getStatus());
        dto.setTotalRecords(operation.getTotalRecords());
        dto.setProcessedRecords(operation.getProcessedRecords());
        dto.setSuccessfulRecords(operation.getSuccessfulRecords());
        dto.setFailedRecords(operation.getFailedRecords());
        dto.setErrorMessage(operation.getErrorMessage());
        dto.setInitiatedBy(operation.getInitiatedBy() != null ? operation.getInitiatedBy().toString() : null);
        dto.setStartedAt(operation.getStartedAt());
        dto.setCompletedAt(operation.getCompletedAt());
        dto.setCreatedAt(operation.getCreatedAt());
        dto.setUpdatedAt(operation.getUpdatedAt());
        
        try {
            if (operation.getCriteria() != null) {
                dto.setCriteria(objectMapper.readValue(operation.getCriteria(), new TypeReference<Map<String, Object>>() {}));
            }
            if (operation.getSelectedIds() != null) {
                dto.setSelectedIds(objectMapper.readValue(operation.getSelectedIds(), new TypeReference<List<String>>() {}));
            }
            if (operation.getUpdateData() != null) {
                dto.setUpdateData(objectMapper.readValue(operation.getUpdateData(), new TypeReference<Map<String, Object>>() {}));
            }
            if (operation.getErrorDetails() != null) {
                dto.setErrorDetails(objectMapper.readValue(operation.getErrorDetails(), new TypeReference<List<Map<String, Object>>>() {}));
            }
        } catch (Exception e) {
            // Ignore JSON parsing errors
        }
        
        return dto;
    }
}

