package com.mybuz.scheduledreports.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mybuz.scheduledreports.dto.ScheduledReportDTO;
import com.mybuz.scheduledreports.model.ScheduledReport;
import com.mybuz.scheduledreports.repository.ScheduledReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ScheduledReportService {
    
    @Autowired
    private ScheduledReportRepository repository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private ReportSchedulerService schedulerService;
    
    public List<ScheduledReportDTO> getUserScheduledReports(String userId) {
        return repository.findByUserIdAndIsActiveTrueOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<ScheduledReportDTO> getScheduledReportsByReportId(UUID reportId) {
        return repository.findByReportId(reportId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<ScheduledReportDTO> getScheduledReportById(UUID id) {
        return repository.findById(id)
                .map(this::toDTO);
    }
    
    public ScheduledReportDTO createScheduledReport(ScheduledReportDTO dto) {
        ScheduledReport scheduledReport = toEntity(dto);
        
        // Calculate next execution time
        scheduledReport.setNextExecutionAt(calculateNextExecution(scheduledReport));
        
        scheduledReport = repository.save(scheduledReport);
        
        // Schedule the job
        if (scheduledReport.getIsActive()) {
            schedulerService.scheduleReport(scheduledReport);
        }
        
        return toDTO(scheduledReport);
    }
    
    public Optional<ScheduledReportDTO> updateScheduledReport(UUID id, ScheduledReportDTO dto) {
        return repository.findById(id).map(existing -> {
            existing.setScheduleName(dto.getScheduleName());
            existing.setDescription(dto.getDescription());
            existing.setFrequency(dto.getFrequency());
            existing.setCronExpression(dto.getCronExpression());
            existing.setScheduleTime(dto.getScheduleTime());
            existing.setScheduleDay(dto.getScheduleDay());
            existing.setDeliveryFormat(dto.getDeliveryFormat());
            try {
                existing.setRecipientEmails(objectMapper.writeValueAsString(dto.getRecipientEmails()));
            } catch (Exception e) {
                // Ignore
            }
            existing.setEmailSubject(dto.getEmailSubject());
            existing.setEmailBody(dto.getEmailBody());
            existing.setReportParameters(dto.getReportParameters());
            existing.setIsActive(dto.getIsActive());
            
            // Recalculate next execution
            existing.setNextExecutionAt(calculateNextExecution(existing));
            
            existing = repository.save(existing);
            
            // Reschedule the job
            schedulerService.rescheduleReport(existing);
            
            return toDTO(existing);
        });
    }
    
    public void deleteScheduledReport(UUID id) {
        repository.findById(id).ifPresent(scheduledReport -> {
            schedulerService.unscheduleReport(scheduledReport.getId());
            repository.delete(scheduledReport);
        });
    }
    
    public void toggleActive(UUID id) {
        repository.findById(id).ifPresent(scheduledReport -> {
            scheduledReport.setIsActive(!scheduledReport.getIsActive());
            repository.save(scheduledReport);
            
            if (scheduledReport.getIsActive()) {
                schedulerService.scheduleReport(scheduledReport);
            } else {
                schedulerService.unscheduleReport(scheduledReport.getId());
            }
        });
    }
    
    private LocalDateTime calculateNextExecution(ScheduledReport scheduledReport) {
        // This is a simplified calculation
        // In production, use a proper cron parser or scheduling library
        LocalDateTime now = LocalDateTime.now();
        
        switch (scheduledReport.getFrequency()) {
            case DAILY:
                return now.plusDays(1).withHour(parseHour(scheduledReport.getScheduleTime()))
                        .withMinute(parseMinute(scheduledReport.getScheduleTime()));
            case WEEKLY:
                // Calculate next week's day
                return now.plusWeeks(1);
            case MONTHLY:
                return now.plusMonths(1);
            case QUARTERLY:
                return now.plusMonths(3);
            case YEARLY:
                return now.plusYears(1);
            case CUSTOM:
                // Use cron expression
                return now.plusDays(1); // Simplified
            default:
                return now.plusDays(1);
        }
    }
    
    private int parseHour(String time) {
        if (time == null || !time.contains(":")) return 9;
        return Integer.parseInt(time.split(":")[0]);
    }
    
    private int parseMinute(String time) {
        if (time == null || !time.contains(":")) return 0;
        return Integer.parseInt(time.split(":")[1]);
    }
    
    private ScheduledReportDTO toDTO(ScheduledReport scheduledReport) {
        ScheduledReportDTO dto = new ScheduledReportDTO();
        dto.setId(scheduledReport.getId());
        dto.setScheduleName(scheduledReport.getScheduleName());
        dto.setDescription(scheduledReport.getDescription());
        dto.setReportId(scheduledReport.getReportId());
        dto.setUserId(scheduledReport.getUserId());
        dto.setFrequency(scheduledReport.getFrequency());
        dto.setCronExpression(scheduledReport.getCronExpression());
        dto.setScheduleTime(scheduledReport.getScheduleTime());
        dto.setScheduleDay(scheduledReport.getScheduleDay());
        dto.setDeliveryFormat(scheduledReport.getDeliveryFormat());
        try {
            dto.setRecipientEmails(objectMapper.readValue(
                scheduledReport.getRecipientEmails(),
                new TypeReference<List<String>>() {}
            ));
        } catch (Exception e) {
            dto.setRecipientEmails(List.of());
        }
        dto.setEmailSubject(scheduledReport.getEmailSubject());
        dto.setEmailBody(scheduledReport.getEmailBody());
        dto.setReportParameters(scheduledReport.getReportParameters());
        dto.setIsActive(scheduledReport.getIsActive());
        dto.setLastExecutedAt(scheduledReport.getLastExecutedAt());
        dto.setNextExecutionAt(scheduledReport.getNextExecutionAt());
        dto.setExecutionCount(scheduledReport.getExecutionCount());
        dto.setFailureCount(scheduledReport.getFailureCount());
        dto.setLastError(scheduledReport.getLastError());
        dto.setCreatedAt(scheduledReport.getCreatedAt());
        dto.setUpdatedAt(scheduledReport.getUpdatedAt());
        return dto;
    }
    
    private ScheduledReport toEntity(ScheduledReportDTO dto) {
        ScheduledReport scheduledReport = new ScheduledReport();
        scheduledReport.setScheduleName(dto.getScheduleName());
        scheduledReport.setDescription(dto.getDescription());
        scheduledReport.setReportId(dto.getReportId());
        scheduledReport.setUserId(dto.getUserId());
        scheduledReport.setFrequency(dto.getFrequency());
        scheduledReport.setCronExpression(dto.getCronExpression());
        scheduledReport.setScheduleTime(dto.getScheduleTime());
        scheduledReport.setScheduleDay(dto.getScheduleDay());
        scheduledReport.setDeliveryFormat(dto.getDeliveryFormat());
        try {
            scheduledReport.setRecipientEmails(objectMapper.writeValueAsString(dto.getRecipientEmails()));
        } catch (Exception e) {
            scheduledReport.setRecipientEmails("[]");
        }
        scheduledReport.setEmailSubject(dto.getEmailSubject());
        scheduledReport.setEmailBody(dto.getEmailBody());
        scheduledReport.setReportParameters(dto.getReportParameters());
        scheduledReport.setIsActive(dto.getIsActive());
        return scheduledReport;
    }
}

