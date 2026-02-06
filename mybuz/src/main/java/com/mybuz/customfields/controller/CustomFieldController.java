package com.mybuz.customfields.controller;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mybuz.customfields.dto.BulkFieldValueRequest;
import com.mybuz.customfields.dto.CustomFieldDTO;
import com.mybuz.customfields.service.CustomFieldService;

import jakarta.validation.Valid;

@RestController("customFieldsCustomFieldController")
@RequestMapping("/api/custom-fields")
//@CrossOrigin(origins = "*")
public class CustomFieldController {
    
    @Autowired
    private CustomFieldService customFieldService;
    
    @GetMapping("/entity/{entityType}")
    public ResponseEntity<List<CustomFieldDTO>> getFieldsByEntityType(@PathVariable String entityType) {
        List<CustomFieldDTO> fields = customFieldService.getFieldsByEntityType(entityType);
        return ResponseEntity.ok(fields);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<CustomFieldDTO> getFieldById(@PathVariable UUID id) {
        return customFieldService.getFieldById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<CustomFieldDTO> createField(@Valid @RequestBody CustomFieldDTO dto) {
        try {
            CustomFieldDTO created = customFieldService.createField(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(null);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<CustomFieldDTO> updateField(@PathVariable UUID id,
                                                      @Valid @RequestBody CustomFieldDTO dto) {
        try {
            return customFieldService.updateField(id, dto)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(null);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteField(@PathVariable UUID id) {
        try {
            customFieldService.deleteField(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/values/{entityType}/{entityId}")
    public ResponseEntity<Map<UUID, Object>> getFieldValues(@PathVariable String entityType,
                                                            @PathVariable UUID entityId) {
        Map<UUID, Object> values = customFieldService.getFieldValues(entityType, entityId);
        return ResponseEntity.ok(values);
    }
    
    @PostMapping("/values")
    public ResponseEntity<Void> saveFieldValues(@Valid @RequestBody BulkFieldValueRequest request) {
        try {
            customFieldService.saveFieldValues(
                    request.getEntityType(),
                    request.getEntityId(),
                    request.getFieldValues()
            );
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @DeleteMapping("/values/{entityType}/{entityId}")
    public ResponseEntity<Void> deleteFieldValues(@PathVariable String entityType,
                                                 @PathVariable UUID entityId) {
        customFieldService.deleteFieldValues(entityType, entityId);
        return ResponseEntity.noContent().build();
    }
}

