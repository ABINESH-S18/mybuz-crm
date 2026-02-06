package com.mybuz.dashboard.controller;

import com.mybuz.dashboard.dto.DashboardDTO;
import com.mybuz.dashboard.service.DashboardService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/dashboards")
//@CrossOrigin(origins = "*")
public class DashboardController {
    
    @Autowired
    private DashboardService dashboardService;
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<DashboardDTO>> getUserDashboards(@PathVariable String userId) {
        return ResponseEntity.ok(dashboardService.getUserDashboards(userId));
    }
    
    @GetMapping("/shared")
    public ResponseEntity<List<DashboardDTO>> getSharedDashboards() {
        return ResponseEntity.ok(dashboardService.getSharedDashboards());
    }
    
    @GetMapping("/default/{userId}")
    public ResponseEntity<DashboardDTO> getDefaultDashboard(@PathVariable String userId) {
        return dashboardService.getDefaultDashboard(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<DashboardDTO> getDashboardById(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return dashboardService.getDashboardById(id, userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<DashboardDTO> createDashboard(
            @Valid @RequestBody DashboardDTO dto,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        if (userId != null) {
            dto.setUserId(userId);
        }
        DashboardDTO created = dashboardService.createDashboard(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<DashboardDTO> updateDashboard(
            @PathVariable UUID id,
            @Valid @RequestBody DashboardDTO dto,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return dashboardService.updateDashboard(id, dto, userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDashboard(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        dashboardService.deleteDashboard(id, userId);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/{id}/refresh")
    public ResponseEntity<DashboardDTO> refreshDashboard(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        try {
            DashboardDTO refreshed = dashboardService.refreshDashboard(id, userId);
            return ResponseEntity.ok(refreshed);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}

