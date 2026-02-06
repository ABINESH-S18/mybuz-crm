package com.mybuz.modulebuilder.controller;

import java.util.List;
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

import com.mybuz.modulebuilder.dto.CustomFieldDTO;
import com.mybuz.modulebuilder.service.CustomFieldService;

import jakarta.validation.Valid;

@RestController("moduleBuilderCustomFieldController")
@RequestMapping("/api/module-builder/modules/{moduleId}/fields")
//@CrossOrigin(origins = "*")
public class CustomFieldController {
    
    @Autowired
    private CustomFieldService fieldService;
    
    @GetMapping
    public ResponseEntity<List<CustomFieldDTO>> getFieldsByModule(@PathVariable UUID moduleId) {
        return ResponseEntity.ok(fieldService.getFieldsByModule(moduleId));
    }
    
    @PostMapping
    public ResponseEntity<CustomFieldDTO> createField(
            @PathVariable UUID moduleId,
            @Valid @RequestBody CustomFieldDTO dto) {
        dto.setModuleId(moduleId);
        CustomFieldDTO created = fieldService.createField(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<CustomFieldDTO> updateField(
            @PathVariable UUID moduleId,
            @PathVariable UUID id,
            @Valid @RequestBody CustomFieldDTO dto) {
        dto.setModuleId(moduleId);
        CustomFieldDTO updated = fieldService.updateField(id, dto);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteField(@PathVariable UUID id) {
        fieldService.deleteField(id);
        return ResponseEntity.noContent().build();
    }
}

