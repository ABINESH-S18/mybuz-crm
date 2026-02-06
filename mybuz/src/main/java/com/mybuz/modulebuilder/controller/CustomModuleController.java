package com.mybuz.modulebuilder.controller;

import com.mybuz.modulebuilder.dto.CustomModuleDTO;
import com.mybuz.modulebuilder.service.CustomModuleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/module-builder/modules")
//@CrossOrigin(origins = "*")
public class CustomModuleController {
    
    @Autowired
    private CustomModuleService moduleService;
    
    @GetMapping
    public ResponseEntity<List<CustomModuleDTO>> getAllModules() {
        return ResponseEntity.ok(moduleService.getAllModules());
    }
    
    @GetMapping("/active")
    public ResponseEntity<List<CustomModuleDTO>> getActiveModules() {
        return ResponseEntity.ok(moduleService.getActiveModules());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<CustomModuleDTO> getModuleById(@PathVariable UUID id) {
        CustomModuleDTO module = moduleService.getModuleById(id);
        if (module != null) {
            return ResponseEntity.ok(module);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping
    public ResponseEntity<CustomModuleDTO> createModule(@Valid @RequestBody CustomModuleDTO dto) {
        try {
            CustomModuleDTO created = moduleService.createModule(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<CustomModuleDTO> updateModule(
            @PathVariable UUID id,
            @Valid @RequestBody CustomModuleDTO dto) {
        CustomModuleDTO updated = moduleService.updateModule(id, dto);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping("/{id}/activate")
    public ResponseEntity<Void> activateModule(@PathVariable UUID id) {
        try {
            moduleService.activateModule(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PostMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateModule(@PathVariable UUID id) {
        moduleService.deactivateModule(id);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModule(@PathVariable UUID id) {
        try {
            moduleService.deleteModule(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}

