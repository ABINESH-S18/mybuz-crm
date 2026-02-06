package com.mybuz.reporting.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.reporting.dto.ReportDataDTO;
import com.mybuz.reporting.dto.ReportDTO;
import com.mybuz.reporting.dto.ReportExecutionRequest;
import com.mybuz.reporting.model.Report;
import com.mybuz.reporting.model.ReportExecution;
import com.mybuz.reporting.repository.ReportExecutionRepository;
import com.mybuz.reporting.repository.ReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service("reportingReportService")
@Transactional
public class ReportService {
    
    @Autowired
    private ReportRepository reportRepository;
    
    @Autowired
    private ReportExecutionRepository executionRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private ReportDataService reportDataService;
    
    public List<ReportDTO> getReportsByEntityType(String entityType) {
        return reportRepository.findByEntityTypeAndIsActiveTrueOrderByReportNameAsc(entityType)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<ReportDTO> getReportsByCategory(String category) {
        return reportRepository.findByCategoryAndIsActiveTrueOrderByReportNameAsc(category)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<ReportDTO> getSharedReports() {
        return reportRepository.findByIsSharedTrueAndIsActiveTrueOrderByReportNameAsc()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<ReportDTO> getReportById(UUID id) {
        return reportRepository.findById(id)
                .map(this::toDTO);
    }
    
    public ReportDTO createReport(ReportDTO dto) {
        // Check if report name already exists for this entity type
        if (reportRepository.findByReportNameAndEntityType(dto.getReportName(), dto.getEntityType()).isPresent()) {
            throw new IllegalArgumentException("Report name already exists for this entity type");
        }
        
        Report report = toEntity(dto);
        report = reportRepository.save(report);
        return toDTO(report);
    }
    
    public Optional<ReportDTO> updateReport(UUID id, ReportDTO dto) {
        return reportRepository.findById(id).map(existing -> {
            // Check if name is being changed and if it conflicts
            if (!existing.getReportName().equals(dto.getReportName())) {
                if (reportRepository.findByReportNameAndEntityType(dto.getReportName(), dto.getEntityType()).isPresent()) {
                    throw new IllegalArgumentException("Report name already exists for this entity type");
                }
            }
            
            existing.setReportName(dto.getReportName());
            existing.setDescription(dto.getDescription());
            existing.setReportType(dto.getReportType());
            existing.setChartType(dto.getChartType());
            existing.setQueryConfig(dto.getQueryConfig());
            existing.setFilterCriteria(dto.getFilterCriteria());
            existing.setGroupByFields(dto.getGroupByFields());
            existing.setAggregationFields(dto.getAggregationFields());
            existing.setSortConfig(dto.getSortConfig());
            existing.setCategory(dto.getCategory());
            existing.setIsActive(dto.getIsActive());
            existing.setIsShared(dto.getIsShared());
            existing.setIsScheduled(dto.getIsScheduled());
            existing.setScheduleConfig(dto.getScheduleConfig());
            
            existing = reportRepository.save(existing);
            return toDTO(existing);
        });
    }
    
    public void deleteReport(UUID id) {
        reportRepository.deleteById(id);
    }
    
    public ReportDataDTO executeReport(UUID reportId, ReportExecutionRequest request, String executedBy) {
        long startTime = System.currentTimeMillis();
        
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Report not found"));
        
        // Execute report using ReportDataService
        ReportDataDTO reportData = reportDataService.executeReport(report, request);
        
        long executionTime = System.currentTimeMillis() - startTime;
        reportData.setExecutionTimeMs(executionTime);
        
        // Save execution record
        ReportExecution execution = new ReportExecution();
        execution.setReportId(reportId);
        execution.setExecutedBy(executedBy);
        execution.setExecutionTimeMs(executionTime);
        execution.setRecordCount(reportData.getTotalRecords() != null ? reportData.getTotalRecords().intValue() : 0);
        execution.setOutputFormat(request.getOutputFormat());
        try {
            execution.setParameters(objectMapper.writeValueAsString(request.getParameters()));
        } catch (Exception e) {
            // Ignore
        }
        executionRepository.save(execution);
        
        return reportData;
    }
    
    public List<ReportExecution> getReportExecutions(UUID reportId) {
        return executionRepository.findByReportIdOrderByExecutedAtDesc(reportId);
    }
    
    private ReportDTO toDTO(Report report) {
        ReportDTO dto = new ReportDTO();
        dto.setId(report.getId());
        dto.setReportName(report.getReportName());
        dto.setDescription(report.getDescription());
        dto.setEntityType(report.getEntityType());
        dto.setReportType(report.getReportType());
        dto.setChartType(report.getChartType());
        dto.setQueryConfig(report.getQueryConfig());
        dto.setFilterCriteria(report.getFilterCriteria());
        dto.setGroupByFields(report.getGroupByFields());
        dto.setAggregationFields(report.getAggregationFields());
        dto.setSortConfig(report.getSortConfig());
        dto.setCategory(report.getCategory());
        dto.setIsActive(report.getIsActive());
        dto.setIsShared(report.getIsShared());
        dto.setIsScheduled(report.getIsScheduled());
        dto.setScheduleConfig(report.getScheduleConfig());
        dto.setCreatedBy(report.getCreatedBy());
        dto.setCreatedAt(report.getCreatedAt());
        dto.setUpdatedAt(report.getUpdatedAt());
        return dto;
    }
    
    private Report toEntity(ReportDTO dto) {
        Report report = new Report();
        report.setReportName(dto.getReportName());
        report.setDescription(dto.getDescription());
        report.setEntityType(dto.getEntityType());
        report.setReportType(dto.getReportType());
        report.setChartType(dto.getChartType());
        report.setQueryConfig(dto.getQueryConfig());
        report.setFilterCriteria(dto.getFilterCriteria());
        report.setGroupByFields(dto.getGroupByFields());
        report.setAggregationFields(dto.getAggregationFields());
        report.setSortConfig(dto.getSortConfig());
        report.setCategory(dto.getCategory());
        report.setIsActive(dto.getIsActive());
        report.setIsShared(dto.getIsShared());
        report.setIsScheduled(dto.getIsScheduled());
        report.setScheduleConfig(dto.getScheduleConfig());
        report.setCreatedBy(dto.getCreatedBy());
        return report;
    }
}

