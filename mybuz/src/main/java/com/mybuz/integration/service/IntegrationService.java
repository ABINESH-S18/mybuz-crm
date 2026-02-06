package com.mybuz.integration.service;

import com.mybuz.integration.dto.IntegrationDTO;
import com.mybuz.integration.dto.IntegrationLogDTO;
import com.mybuz.integration.model.Integration;
import com.mybuz.integration.model.IntegrationLog;
import com.mybuz.integration.repository.IntegrationLogRepository;
import com.mybuz.integration.repository.IntegrationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class IntegrationService {
    
    @Autowired
    private IntegrationRepository integrationRepository;
    
    @Autowired
    private IntegrationLogRepository logRepository;
    
    public List<IntegrationDTO> findAll() {
        return integrationRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<IntegrationDTO> findActiveIntegrations() {
        return integrationRepository.findActiveIntegrations().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<IntegrationDTO> findById(UUID id) {
        return integrationRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }
    
    public List<IntegrationDTO> findByIntegrationType(String type) {
        return integrationRepository.findByIntegrationType(type).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<IntegrationDTO> findByProvider(String provider) {
        return integrationRepository.findByProvider(provider).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<IntegrationDTO> search(String searchTerm) {
        return integrationRepository.searchIntegrations(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public IntegrationDTO create(IntegrationDTO integrationDTO) {
        Integration integration = convertToEntity(integrationDTO);
        integration = integrationRepository.save(integration);
        return convertToDTO(integration);
    }
    
    public Optional<IntegrationDTO> update(UUID id, IntegrationDTO integrationDTO) {
        return integrationRepository.findByIdAndDeletedAtIsNull(id).map(integration -> {
            updateEntityFromDTO(integration, integrationDTO);
            integration = integrationRepository.save(integration);
            return convertToDTO(integration);
        });
    }
    
    public boolean delete(UUID id) {
        return integrationRepository.findByIdAndDeletedAtIsNull(id).map(integration -> {
            integration.setDeletedAt(LocalDateTime.now());
            integrationRepository.save(integration);
            return true;
        }).orElse(false);
    }
    
    public IntegrationDTO testConnection(UUID id) {
        return integrationRepository.findByIdAndDeletedAtIsNull(id).map(integration -> {
            try {
                // TODO: Implement actual connection test based on integration type
                // This would make HTTP requests, validate credentials, etc.
                integration.setStatus("Active");
                integration.setErrorMessage(null);
                integration = integrationRepository.save(integration);
                
                // Log the test
                logIntegrationActivity(id, "Test", "Outbound", "Connection Test", "GET", 200, null, "Connection successful", null);
                
                return convertToDTO(integration);
            } catch (Exception e) {
                integration.setStatus("Error");
                integration.setErrorMessage(e.getMessage());
                integration = integrationRepository.save(integration);
                
                logIntegrationActivity(id, "Error", "Outbound", "Connection Test", "GET", null, null, null, e.getMessage());
                
                return convertToDTO(integration);
            }
        }).orElseThrow(() -> new RuntimeException("Integration not found"));
    }
    
    public void logIntegrationActivity(UUID integrationId, String logType, String direction, 
                                        String endpoint, String method, Integer statusCode,
                                        String requestBody, String responseBody, String errorMessage) {
        IntegrationLog log = new IntegrationLog();
        log.setIntegrationId(integrationId);
        log.setLogType(logType);
        log.setDirection(direction);
        log.setEndpoint(endpoint);
        log.setMethod(method);
        log.setStatusCode(statusCode);
        log.setRequestBody(requestBody);
        log.setResponseBody(responseBody);
        log.setErrorMessage(errorMessage);
        logRepository.save(log);
    }
    
    public List<IntegrationLogDTO> getIntegrationLogs(UUID integrationId) {
        return logRepository.findByIntegrationIdOrderByCreatedAtDesc(integrationId).stream()
                .map(this::convertLogToDTO)
                .collect(Collectors.toList());
    }
    
    private IntegrationDTO convertToDTO(Integration integration) {
        IntegrationDTO dto = new IntegrationDTO();
        dto.setId(integration.getId().toString());
        dto.setName(integration.getName());
        dto.setDescription(integration.getDescription());
        dto.setIntegrationType(integration.getIntegrationType());
        dto.setProvider(integration.getProvider());
        dto.setBaseUrl(integration.getBaseUrl());
        // Don't expose sensitive data in list views
        // dto.setApiKey(integration.getApiKey());
        // dto.setApiSecret(integration.getApiSecret());
        // dto.setAccessToken(integration.getAccessToken());
        dto.setAuthType(integration.getAuthType());
        dto.setWebhookUrl(integration.getWebhookUrl());
        dto.setConfig(integration.getConfig());
        dto.setStatus(integration.getStatus());
        dto.setIsActive(integration.getIsActive());
        dto.setLastSyncAt(integration.getLastSyncAt());
        dto.setSyncFrequency(integration.getSyncFrequency());
        dto.setErrorMessage(integration.getErrorMessage());
        dto.setCreatedAt(integration.getCreatedAt());
        dto.setUpdatedAt(integration.getUpdatedAt());
        return dto;
    }
    
    public IntegrationDTO convertToDTOWithSecrets(Integration integration) {
        IntegrationDTO dto = convertToDTO(integration);
        dto.setApiKey(integration.getApiKey());
        dto.setApiSecret(integration.getApiSecret());
        dto.setAccessToken(integration.getAccessToken());
        dto.setRefreshToken(integration.getRefreshToken());
        dto.setTokenExpiresAt(integration.getTokenExpiresAt());
        dto.setWebhookSecret(integration.getWebhookSecret());
        return dto;
    }
    
    private Integration convertToEntity(IntegrationDTO dto) {
        Integration integration = new Integration();
        updateEntityFromDTO(integration, dto);
        return integration;
    }
    
    private void updateEntityFromDTO(Integration integration, IntegrationDTO dto) {
        if (dto.getName() != null) integration.setName(dto.getName());
        if (dto.getDescription() != null) integration.setDescription(dto.getDescription());
        if (dto.getIntegrationType() != null) integration.setIntegrationType(dto.getIntegrationType());
        if (dto.getProvider() != null) integration.setProvider(dto.getProvider());
        if (dto.getBaseUrl() != null) integration.setBaseUrl(dto.getBaseUrl());
        if (dto.getApiKey() != null) integration.setApiKey(dto.getApiKey());
        if (dto.getApiSecret() != null) integration.setApiSecret(dto.getApiSecret());
        if (dto.getAccessToken() != null) integration.setAccessToken(dto.getAccessToken());
        if (dto.getRefreshToken() != null) integration.setRefreshToken(dto.getRefreshToken());
        if (dto.getTokenExpiresAt() != null) integration.setTokenExpiresAt(dto.getTokenExpiresAt());
        if (dto.getAuthType() != null) integration.setAuthType(dto.getAuthType());
        if (dto.getWebhookUrl() != null) integration.setWebhookUrl(dto.getWebhookUrl());
        if (dto.getWebhookSecret() != null) integration.setWebhookSecret(dto.getWebhookSecret());
        if (dto.getConfig() != null) integration.setConfig(dto.getConfig());
        if (dto.getStatus() != null) integration.setStatus(dto.getStatus());
        if (dto.getIsActive() != null) integration.setIsActive(dto.getIsActive());
        if (dto.getSyncFrequency() != null) integration.setSyncFrequency(dto.getSyncFrequency());
    }
    
    private IntegrationLogDTO convertLogToDTO(IntegrationLog log) {
        IntegrationLogDTO dto = new IntegrationLogDTO();
        dto.setId(log.getId().toString());
        dto.setIntegrationId(log.getIntegrationId().toString());
        dto.setLogType(log.getLogType());
        dto.setDirection(log.getDirection());
        dto.setEndpoint(log.getEndpoint());
        dto.setMethod(log.getMethod());
        dto.setStatusCode(log.getStatusCode());
        dto.setRequestBody(log.getRequestBody());
        dto.setResponseBody(log.getResponseBody());
        dto.setErrorMessage(log.getErrorMessage());
        dto.setDurationMs(log.getDurationMs());
        dto.setCreatedAt(log.getCreatedAt());
        return dto;
    }
}

