package com.mybuz.businesshours.controller;

import com.mybuz.businesshours.dto.BusinessHoursCheckDTO;
import com.mybuz.businesshours.dto.BusinessHoursDTO;
import com.mybuz.businesshours.service.BusinessHoursService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/business-hours")
//@CrossOrigin(origins = "*")
public class BusinessHoursController {
    
    @Autowired
    private BusinessHoursService businessHoursService;
    
    @GetMapping("/entity/{entityType}")
    public ResponseEntity<List<BusinessHoursDTO>> getBusinessHoursByEntityType(@PathVariable String entityType) {
        return ResponseEntity.ok(businessHoursService.getBusinessHoursByEntityType(entityType));
    }
    
    @GetMapping("/entity/{entityType}/{entityId}")
    public ResponseEntity<BusinessHoursDTO> getBusinessHoursByEntity(
            @PathVariable String entityType,
            @PathVariable String entityId) {
        return businessHoursService.getBusinessHoursByEntity(entityType, entityId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/default")
    public ResponseEntity<BusinessHoursDTO> getDefaultBusinessHours() {
        return businessHoursService.getDefaultBusinessHours()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<BusinessHoursDTO> getBusinessHoursById(@PathVariable UUID id) {
        return businessHoursService.getBusinessHoursByEntityType("GLOBAL")
                .stream()
                .filter(bh -> bh.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<BusinessHoursDTO> createBusinessHours(@Valid @RequestBody BusinessHoursDTO dto) {
        BusinessHoursDTO created = businessHoursService.createBusinessHours(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<BusinessHoursDTO> updateBusinessHours(
            @PathVariable UUID id,
            @Valid @RequestBody BusinessHoursDTO dto) {
        return businessHoursService.updateBusinessHours(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBusinessHours(@PathVariable UUID id) {
        businessHoursService.deleteBusinessHours(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/check")
    public ResponseEntity<BusinessHoursCheckDTO> checkBusinessHours(
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String entityId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime checkTime) {
        if (checkTime == null) {
            checkTime = LocalDateTime.now();
        }
        BusinessHoursCheckDTO result = businessHoursService.checkBusinessHours(
            entityType != null ? entityType : "GLOBAL",
            entityId,
            checkTime
        );
        return ResponseEntity.ok(result);
    }
}

