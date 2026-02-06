package com.mybuz.integration.controller;

import com.mybuz.integration.dto.IntegrationDTO;
import com.mybuz.integration.dto.IntegrationLogDTO;
import com.mybuz.integration.service.IntegrationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/integrations")
//@CrossOrigin(origins = "*")
public class IntegrationController {
    
    @Autowired
    private IntegrationService integrationService;
    
    @GetMapping
    public ResponseEntity<List<IntegrationDTO>> getAllIntegrations(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String provider,
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly) {
        
        if (activeOnly) {
            return ResponseEntity.ok(integrationService.findActiveIntegrations());
        }
        
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(integrationService.search(search));
        }
        
        if (type != null && !type.isEmpty()) {
            return ResponseEntity.ok(integrationService.findByIntegrationType(type));
        }
        
        if (provider != null && !provider.isEmpty()) {
            return ResponseEntity.ok(integrationService.findByProvider(provider));
        }
        
        return ResponseEntity.ok(integrationService.findAll());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<IntegrationDTO> getIntegrationById(@PathVariable UUID id) {
        return integrationService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/{id}/logs")
    public ResponseEntity<List<IntegrationLogDTO>> getIntegrationLogs(@PathVariable UUID id) {
        return ResponseEntity.ok(integrationService.getIntegrationLogs(id));
    }
    
    @PostMapping
    public ResponseEntity<IntegrationDTO> createIntegration(@Valid @RequestBody IntegrationDTO integrationDTO) {
        IntegrationDTO created = integrationService.create(integrationDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<IntegrationDTO> updateIntegration(@PathVariable UUID id,
                                                               @Valid @RequestBody IntegrationDTO integrationDTO) {
        return integrationService.update(id, integrationDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/{id}/test")
    public ResponseEntity<IntegrationDTO> testConnection(@PathVariable UUID id) {
        IntegrationDTO result = integrationService.testConnection(id);
        return ResponseEntity.ok(result);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIntegration(@PathVariable UUID id) {
        if (integrationService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping("/webhook/{id}")
    public ResponseEntity<Void> receiveWebhook(@PathVariable UUID id, @RequestBody(required = false) String payload) {
        // TODO: Process webhook payload
        // This would validate the webhook, process the payload, and trigger appropriate actions
        return ResponseEntity.ok().build();
    }
}

