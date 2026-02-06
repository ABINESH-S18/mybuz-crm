package com.mybuz.dynamicfields.controller;

import com.mybuz.dynamicfields.dto.DynamicFieldDTO;
import com.mybuz.dynamicfields.service.DynamicFieldService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/dynamic-fields")
//@CrossOrigin(origins = "*")
public class DynamicFieldController {
    
    @Autowired
    private DynamicFieldService fieldService;
    
    @GetMapping("/entity/{entityType}")
    public ResponseEntity<List<DynamicFieldDTO>> getFieldsByEntity(@PathVariable String entityType) {
        return ResponseEntity.ok(fieldService.getFieldsByEntity(entityType));
    }
    
    @GetMapping("/entity/{entityType}/active")
    public ResponseEntity<List<DynamicFieldDTO>> getActiveFieldsByEntity(@PathVariable String entityType) {
        return ResponseEntity.ok(fieldService.getActiveFieldsByEntity(entityType));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<DynamicFieldDTO> getFieldById(@PathVariable UUID id) {
        DynamicFieldDTO field = fieldService.getFieldById(id);
        if (field != null) {
            return ResponseEntity.ok(field);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping
    public ResponseEntity<DynamicFieldDTO> createField(@Valid @RequestBody DynamicFieldDTO dto) {
        try {
            DynamicFieldDTO created = fieldService.createField(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<DynamicFieldDTO> updateField(
            @PathVariable UUID id,
            @Valid @RequestBody DynamicFieldDTO dto) {
        try {
            DynamicFieldDTO updated = fieldService.updateField(id, dto);
            if (updated != null) {
                return ResponseEntity.ok(updated);
            }
            return ResponseEntity.notFound().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PostMapping("/{id}/activate")
    public ResponseEntity<Void> activateField(@PathVariable UUID id) {
        fieldService.activateField(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateField(@PathVariable UUID id) {
        fieldService.deactivateField(id);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteField(@PathVariable UUID id) {
        fieldService.deleteField(id);
        return ResponseEntity.noContent().build();
    }
}

