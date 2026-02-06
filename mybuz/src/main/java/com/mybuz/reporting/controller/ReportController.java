package com.mybuz.reporting.controller;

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
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mybuz.reporting.dto.ReportDTO;
import com.mybuz.reporting.dto.ReportDataDTO;
import com.mybuz.reporting.dto.ReportExecutionRequest;
import com.mybuz.reporting.model.ReportExecution;
import com.mybuz.reporting.service.ReportService;

import jakarta.validation.Valid;

@RestController("reportingReportController")
@RequestMapping("/api/reports")
//@CrossOrigin(origins = "*")
public class ReportController {
    
    @Autowired
    private ReportService reportService;
    
    @GetMapping("/entity/{entityType}")
    public ResponseEntity<List<ReportDTO>> getReportsByEntityType(@PathVariable String entityType) {
        return ResponseEntity.ok(reportService.getReportsByEntityType(entityType));
    }
    
    @GetMapping("/category/{category}")
    public ResponseEntity<List<ReportDTO>> getReportsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(reportService.getReportsByCategory(category));
    }
    
    @GetMapping("/shared")
    public ResponseEntity<List<ReportDTO>> getSharedReports() {
        return ResponseEntity.ok(reportService.getSharedReports());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ReportDTO> getReportById(@PathVariable UUID id) {
        return reportService.getReportById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<ReportDTO> createReport(@Valid @RequestBody ReportDTO dto) {
        try {
            ReportDTO created = reportService.createReport(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ReportDTO> updateReport(@PathVariable UUID id,
                                                   @Valid @RequestBody ReportDTO dto) {
        try {
            return reportService.updateReport(id, dto)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReport(@PathVariable UUID id) {
        reportService.deleteReport(id);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/{id}/execute")
    public ResponseEntity<ReportDataDTO> executeReport(@PathVariable UUID id,
                                                        @RequestBody ReportExecutionRequest request,
                                                        @RequestHeader(value = "X-User-Id", required = false) String userId) {
        try {
            ReportDataDTO data = reportService.executeReport(id, request, userId);
            return ResponseEntity.ok(data);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @GetMapping("/{id}/executions")
    public ResponseEntity<List<ReportExecution>> getReportExecutions(@PathVariable UUID id) {
        return ResponseEntity.ok(reportService.getReportExecutions(id));
    }
}

