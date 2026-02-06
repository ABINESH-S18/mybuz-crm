package com.mybuz.scheduledreports.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.scheduledreports.model.ReportExecutionHistory;
import com.mybuz.scheduledreports.model.ScheduledReport;
import com.mybuz.scheduledreports.repository.ReportExecutionHistoryRepository;
import com.mybuz.scheduledreports.repository.ScheduledReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ReportExecutionService {
    
    @Autowired
    private ScheduledReportRepository scheduledReportRepository;
    
    @Autowired
    private ReportExecutionHistoryRepository historyRepository;
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Value("${report.output.dir:./reports/output}")
    private String outputDir;
    
    @Value("${reporting.service.url:http://reporting-service/api/reports}")
    private String reportingServiceUrl;
    
    public void executeScheduledReport(UUID scheduledReportId) {
        long startTime = System.currentTimeMillis();
        
        ScheduledReport scheduledReport = scheduledReportRepository.findById(scheduledReportId)
                .orElseThrow(() -> new RuntimeException("Scheduled report not found"));
        
        ReportExecutionHistory history = new ReportExecutionHistory();
        history.setScheduledReportId(scheduledReportId);
        history.setStatus(ReportExecutionHistory.ExecutionStatus.IN_PROGRESS);
        history.setRecipientEmails(scheduledReport.getRecipientEmails());
        history = historyRepository.save(history);
        
        try {
            // Execute report via reporting service
            String reportUrl = reportingServiceUrl + "/" + scheduledReport.getReportId() + "/execute";
            
            // Build request
            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            
            String requestBody = "{\"outputFormat\":\"" + scheduledReport.getDeliveryFormat() + "\"}";
            if (scheduledReport.getReportParameters() != null) {
                requestBody = scheduledReport.getReportParameters();
            }
            
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<byte[]> response = restTemplate.exchange(
                reportUrl,
                HttpMethod.POST,
                entity,
                byte[].class
            );
            
            // Save output file
            String fileName = "report_" + scheduledReportId + "_" + System.currentTimeMillis() + 
                    "." + scheduledReport.getDeliveryFormat().toString().toLowerCase();
            Path outputPath = Paths.get(outputDir, fileName);
            Files.createDirectories(outputPath.getParent());
            Files.write(outputPath, response.getBody());
            
            history.setOutputFilePath(outputPath.toString());
            history.setStatus(ReportExecutionHistory.ExecutionStatus.SUCCESS);
            history.setCompletedAt(LocalDateTime.now());
            history.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            
            // Send email
            boolean emailSent = emailService.sendReportEmail(scheduledReport, outputPath);
            history.setEmailSent(emailSent);
            
            // Update scheduled report
            scheduledReport.setLastExecutedAt(LocalDateTime.now());
            scheduledReport.setExecutionCount(scheduledReport.getExecutionCount() + 1);
            scheduledReport.setNextExecutionAt(calculateNextExecution(scheduledReport));
            scheduledReportRepository.save(scheduledReport);
            
        } catch (Exception e) {
            history.setStatus(ReportExecutionHistory.ExecutionStatus.FAILED);
            history.setErrorMessage(e.getMessage());
            history.setCompletedAt(LocalDateTime.now());
            history.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            
            scheduledReport.setFailureCount(scheduledReport.getFailureCount() + 1);
            scheduledReport.setLastError(e.getMessage());
            scheduledReportRepository.save(scheduledReport);
        }
        
        historyRepository.save(history);
    }
    
    private LocalDateTime calculateNextExecution(ScheduledReport scheduledReport) {
        // Simplified - would use proper cron calculation
        return LocalDateTime.now().plusDays(1);
    }
}

