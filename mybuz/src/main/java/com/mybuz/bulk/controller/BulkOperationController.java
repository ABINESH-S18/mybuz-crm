package com.mybuz.bulk.controller;

import com.mybuz.bulk.dto.*;
import com.mybuz.bulk.service.BulkOperationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/bulk-operations")
//@CrossOrigin(origins = "*")
public class BulkOperationController {
    
    @Autowired
    private BulkOperationService bulkOperationService;
    
    @GetMapping
    public ResponseEntity<List<BulkOperationDTO>> getAllOperations(
            @RequestParam(required = false) String moduleName,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(bulkOperationService.getAllOperations(moduleName, status));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<BulkOperationDTO> getOperationById(@PathVariable UUID id) {
        return bulkOperationService.getOperationById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/preview")
    public ResponseEntity<BulkOperationPreviewDTO> previewOperation(@Valid @RequestBody BulkOperationRequest request) {
        BulkOperationPreviewDTO preview = bulkOperationService.previewOperation(request);
        return ResponseEntity.ok(preview);
    }
    
    @PostMapping("/execute")
    public ResponseEntity<BulkOperationDTO> executeOperation(
            @Valid @RequestBody BulkOperationRequest request,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        
        UUID userUuid = userId != null ? UUID.fromString(userId) : null;
        BulkOperationDTO operation = bulkOperationService.executeOperation(request, userUuid);
        return ResponseEntity.status(HttpStatus.CREATED).body(operation);
    }
    
    @PutMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelOperation(@PathVariable UUID id) {
        if (bulkOperationService.cancelOperation(id)) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}

