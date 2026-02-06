package com.mybuz.report.controller;

import com.mybuz.report.dto.DashboardStatsDTO;
import com.mybuz.report.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController("reportReportController")
@RequestMapping("/api/reports")
//@CrossOrigin(origins = "*")
public class ReportController {
    
    @Autowired
    private ReportService reportService;
    
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardStatsDTO> getDashboardStats() {
        return ResponseEntity.ok(reportService.getDashboardStats());
    }
    
    @GetMapping("/opportunity-pipeline")
    public ResponseEntity<Map<String, Object>> getOpportunityPipelineReport() {
        return ResponseEntity.ok(reportService.getOpportunityPipelineReport());
    }
    
    @GetMapping("/sales")
    public ResponseEntity<Map<String, Object>> getSalesReport(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return ResponseEntity.ok(reportService.getSalesReport(startDate, endDate));
    }
    
    @GetMapping("/cases")
    public ResponseEntity<Map<String, Object>> getCaseReport(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return ResponseEntity.ok(reportService.getCaseReport(startDate, endDate));
    }
    
    @GetMapping("/activities")
    public ResponseEntity<Map<String, Object>> getActivityReport(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return ResponseEntity.ok(reportService.getActivityReport(startDate, endDate));
    }
}

