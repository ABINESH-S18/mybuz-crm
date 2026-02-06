package com.mybuz.scheduledreports.controller;

import com.mybuz.scheduledreports.dto.ScheduledReportDTO;
import com.mybuz.scheduledreports.service.ScheduledReportService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/scheduled-reports")
//@CrossOrigin(origins = "*")
public class ScheduledReportController {
    
    @Autowired
    private ScheduledReportService scheduledReportService;
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ScheduledReportDTO>> getUserScheduledReports(@PathVariable String userId) {
        return ResponseEntity.ok(scheduledReportService.getUserScheduledReports(userId));
    }
    
    @GetMapping("/report/{reportId}")
    public ResponseEntity<List<ScheduledReportDTO>> getScheduledReportsByReportId(@PathVariable UUID reportId) {
        return ResponseEntity.ok(scheduledReportService.getScheduledReportsByReportId(reportId));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ScheduledReportDTO> getScheduledReportById(@PathVariable UUID id) {
        return scheduledReportService.getScheduledReportById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<ScheduledReportDTO> createScheduledReport(
            @Valid @RequestBody ScheduledReportDTO dto,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        if (userId != null) {
            dto.setUserId(userId);
        }
        ScheduledReportDTO created = scheduledReportService.createScheduledReport(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ScheduledReportDTO> updateScheduledReport(
            @PathVariable UUID id,
            @Valid @RequestBody ScheduledReportDTO dto) {
        return scheduledReportService.updateScheduledReport(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteScheduledReport(@PathVariable UUID id) {
        scheduledReportService.deleteScheduledReport(id);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/{id}/toggle")
    public ResponseEntity<Void> toggleActive(@PathVariable UUID id) {
        scheduledReportService.toggleActive(id);
        return ResponseEntity.ok().build();
    }
}

