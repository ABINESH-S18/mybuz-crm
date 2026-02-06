package com.mybuz.revenuerecognition.service;

import com.mybuz.revenuerecognition.dto.RevenueBreakdownDTO;
import com.mybuz.revenuerecognition.dto.RevenueRecognitionRuleDTO;
import com.mybuz.revenuerecognition.dto.RevenueRecognitionScheduleDTO;
import com.mybuz.revenuerecognition.dto.RevenueSummaryDTO;
import com.mybuz.revenuerecognition.model.RevenueRecognitionRule;
import com.mybuz.revenuerecognition.model.RevenueRecognitionSchedule;
import com.mybuz.revenuerecognition.repository.RevenueRecognitionRuleRepository;
import com.mybuz.revenuerecognition.repository.RevenueRecognitionScheduleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class RevenueRecognitionService {
    
    @Autowired
    private RevenueRecognitionRuleRepository ruleRepository;
    
    @Autowired
    private RevenueRecognitionScheduleRepository scheduleRepository;
    
    public List<RevenueRecognitionRuleDTO> findAllRules() {
        return ruleRepository.findByDeletedAtIsNull().stream()
                .map(this::convertRuleToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<RevenueRecognitionRuleDTO> findRuleById(UUID id) {
        return ruleRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertRuleToDTO);
    }
    
    public RevenueRecognitionRuleDTO createRule(RevenueRecognitionRuleDTO dto) {
        RevenueRecognitionRule rule = convertRuleToEntity(dto);
        rule = ruleRepository.save(rule);
        return convertRuleToDTO(rule);
    }
    
    public Optional<RevenueRecognitionRuleDTO> updateRule(UUID id, RevenueRecognitionRuleDTO dto) {
        return ruleRepository.findByIdAndDeletedAtIsNull(id).map(rule -> {
            updateRuleFromDTO(rule, dto);
            rule = ruleRepository.save(rule);
            return convertRuleToDTO(rule);
        });
    }
    
    public List<RevenueRecognitionScheduleDTO> createRecognitionSchedule(UUID entityId, String entityType, 
                                                                         BigDecimal totalAmount, String productCategory) {
        // Find matching recognition rule
        List<RevenueRecognitionRule> rules = ruleRepository.findMatchingRule(entityType, productCategory);
        
        if (rules.isEmpty()) {
            throw new RuntimeException("No matching revenue recognition rule found");
        }
        
        RevenueRecognitionRule rule = rules.get(0);
        List<RevenueRecognitionScheduleDTO> schedules = new ArrayList<>();
        
        // Create schedule based on recognition type
        switch (rule.getRecognitionType()) {
            case "Immediate":
                schedules.add(createImmediateSchedule(entityId, entityType, totalAmount, rule));
                break;
            case "Time-Based":
                schedules.addAll(createTimeBasedSchedules(entityId, entityType, totalAmount, rule));
                break;
            case "Percentage-Based":
                schedules.addAll(createPercentageBasedSchedules(entityId, entityType, totalAmount, rule));
                break;
            case "Milestone-Based":
                schedules.addAll(createMilestoneBasedSchedules(entityId, entityType, totalAmount, rule));
                break;
        }
        
        return schedules;
    }
    
    private RevenueRecognitionScheduleDTO createImmediateSchedule(UUID entityId, String entityType, 
                                                                  BigDecimal totalAmount, RevenueRecognitionRule rule) {
        RevenueRecognitionSchedule schedule = new RevenueRecognitionSchedule();
        schedule.setRecognitionRule(rule);
        schedule.setEntityId(entityId);
        schedule.setEntityType(entityType);
        schedule.setTotalAmount(totalAmount);
        schedule.setRecognizedAmount(totalAmount);
        schedule.setDeferredAmount(BigDecimal.ZERO);
        schedule.setRecognitionDate(LocalDate.now());
        schedule.setScheduledDate(LocalDate.now());
        schedule.setStatus("Recognized");
        schedule.setRecognizedDate(LocalDate.now());
        
        schedule = scheduleRepository.save(schedule);
        return convertScheduleToDTO(schedule);
    }
    
    private List<RevenueRecognitionScheduleDTO> createTimeBasedSchedules(UUID entityId, String entityType, 
                                                                         BigDecimal totalAmount, RevenueRecognitionRule rule) {
        List<RevenueRecognitionScheduleDTO> schedules = new ArrayList<>();
        int periods = rule.getRecognitionPeriodMonths() != null ? rule.getRecognitionPeriodMonths() : 12;
        BigDecimal amountPerPeriod = totalAmount.divide(BigDecimal.valueOf(periods), 2, RoundingMode.HALF_UP);
        
        LocalDate startDate = LocalDate.now();
        
        for (int i = 0; i < periods; i++) {
            RevenueRecognitionSchedule schedule = new RevenueRecognitionSchedule();
            schedule.setRecognitionRule(rule);
            schedule.setEntityId(entityId);
            schedule.setEntityType(entityType);
            schedule.setTotalAmount(totalAmount);
            schedule.setRecognizedAmount(i == 0 ? amountPerPeriod : BigDecimal.ZERO);
            schedule.setDeferredAmount(i == 0 ? totalAmount.subtract(amountPerPeriod) : amountPerPeriod);
            schedule.setRecognitionDate(startDate.plusMonths(i));
            schedule.setScheduledDate(startDate.plusMonths(i));
            schedule.setPeriodNumber(i + 1);
            schedule.setStatus(i == 0 ? "Recognized" : "Scheduled");
            if (i == 0) {
                schedule.setRecognizedDate(startDate);
            }
            
            schedule = scheduleRepository.save(schedule);
            schedules.add(convertScheduleToDTO(schedule));
        }
        
        return schedules;
    }
    
    private List<RevenueRecognitionScheduleDTO> createPercentageBasedSchedules(UUID entityId, String entityType, 
                                                                              BigDecimal totalAmount, RevenueRecognitionRule rule) {
        List<RevenueRecognitionScheduleDTO> schedules = new ArrayList<>();
        
        // Immediate recognition percentage
        BigDecimal immediatePercent = rule.getRecognitionPercentage() != null 
                ? rule.getRecognitionPercentage() 
                : BigDecimal.valueOf(50);
        BigDecimal immediateAmount = totalAmount.multiply(immediatePercent.divide(BigDecimal.valueOf(100)));
        
        // Create immediate schedule
        RevenueRecognitionSchedule immediate = new RevenueRecognitionSchedule();
        immediate.setRecognitionRule(rule);
        immediate.setEntityId(entityId);
        immediate.setEntityType(entityType);
        immediate.setTotalAmount(totalAmount);
        immediate.setRecognizedAmount(immediateAmount);
        immediate.setDeferredAmount(totalAmount.subtract(immediateAmount));
        immediate.setRecognitionDate(LocalDate.now());
        immediate.setScheduledDate(LocalDate.now());
        immediate.setPeriodNumber(1);
        immediate.setStatus("Recognized");
        immediate.setRecognizedDate(LocalDate.now());
        immediate = scheduleRepository.save(immediate);
        schedules.add(convertScheduleToDTO(immediate));
        
        // Create deferred schedule
        RevenueRecognitionSchedule deferred = new RevenueRecognitionSchedule();
        deferred.setRecognitionRule(rule);
        deferred.setEntityId(entityId);
        deferred.setEntityType(entityType);
        deferred.setTotalAmount(totalAmount);
        deferred.setRecognizedAmount(BigDecimal.ZERO);
        deferred.setDeferredAmount(totalAmount.subtract(immediateAmount));
        deferred.setRecognitionDate(LocalDate.now().plusMonths(1));
        deferred.setScheduledDate(LocalDate.now().plusMonths(1));
        deferred.setPeriodNumber(2);
        deferred.setStatus("Scheduled");
        deferred = scheduleRepository.save(deferred);
        schedules.add(convertScheduleToDTO(deferred));
        
        return schedules;
    }
    
    private List<RevenueRecognitionScheduleDTO> createMilestoneBasedSchedules(UUID entityId, String entityType, 
                                                                               BigDecimal totalAmount, RevenueRecognitionRule rule) {
        List<RevenueRecognitionScheduleDTO> schedules = new ArrayList<>();
        int milestones = rule.getMilestoneCount() != null ? rule.getMilestoneCount() : 3;
        BigDecimal amountPerMilestone = totalAmount.divide(BigDecimal.valueOf(milestones), 2, RoundingMode.HALF_UP);
        
        for (int i = 0; i < milestones; i++) {
            RevenueRecognitionSchedule schedule = new RevenueRecognitionSchedule();
            schedule.setRecognitionRule(rule);
            schedule.setEntityId(entityId);
            schedule.setEntityType(entityType);
            schedule.setTotalAmount(totalAmount);
            schedule.setRecognizedAmount(BigDecimal.ZERO);
            schedule.setDeferredAmount(i == 0 ? totalAmount : amountPerMilestone);
            schedule.setRecognitionDate(LocalDate.now().plusMonths(i));
            schedule.setScheduledDate(LocalDate.now().plusMonths(i));
            schedule.setPeriodNumber(i + 1);
            schedule.setStatus("Scheduled");
            
            schedule = scheduleRepository.save(schedule);
            schedules.add(convertScheduleToDTO(schedule));
        }
        
        return schedules;
    }
    
    @Scheduled(cron = "0 0 1 * * ?") // Run daily at 1 AM
    public void processScheduledRecognition() {
        LocalDate today = LocalDate.now();
        List<RevenueRecognitionSchedule> schedules = scheduleRepository.findScheduledForRecognition(today);
        
        for (RevenueRecognitionSchedule schedule : schedules) {
            recognizeRevenue(schedule.getId());
        }
    }
    
    public Optional<RevenueRecognitionScheduleDTO> recognizeRevenue(UUID scheduleId) {
        return scheduleRepository.findById(scheduleId).map(schedule -> {
            if (!"Scheduled".equals(schedule.getStatus())) {
                return convertScheduleToDTO(schedule);
            }
            
            schedule.setStatus("Recognized");
            schedule.setRecognizedDate(LocalDate.now());
            schedule.setRecognizedAmount(schedule.getDeferredAmount());
            schedule.setDeferredAmount(BigDecimal.ZERO);
            
            schedule = scheduleRepository.save(schedule);
            return convertScheduleToDTO(schedule);
        });
    }
    
    public List<RevenueRecognitionScheduleDTO> getSchedulesForEntity(UUID entityId, String entityType) {
        return scheduleRepository.findByEntityIdAndEntityType(entityId, entityType).stream()
                .map(this::convertScheduleToDTO)
                .collect(Collectors.toList());
    }
    
    public RevenueSummaryDTO getRevenueSummary(LocalDate startDate, LocalDate endDate, UUID accountId) {
        List<RevenueRecognitionSchedule> schedules;
        
        if (accountId != null) {
            schedules = scheduleRepository.findByAccountId(accountId).stream()
                    .filter(s -> s.getRecognitionDate().isAfter(startDate.minusDays(1)) && 
                                s.getRecognitionDate().isBefore(endDate.plusDays(1)))
                    .collect(Collectors.toList());
        } else {
            schedules = scheduleRepository.findAll().stream()
                    .filter(s -> s.getRecognitionDate() != null &&
                               s.getRecognitionDate().isAfter(startDate.minusDays(1)) && 
                               s.getRecognitionDate().isBefore(endDate.plusDays(1)))
                    .collect(Collectors.toList());
        }
        
        RevenueSummaryDTO summary = new RevenueSummaryDTO();
        summary.setStartDate(startDate);
        summary.setEndDate(endDate);
        summary.setScheduleCount(schedules.size());
        
        BigDecimal totalRecognized = schedules.stream()
                .filter(s -> "Recognized".equals(s.getStatus()))
                .map(RevenueRecognitionSchedule::getRecognizedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        summary.setTotalRecognized(totalRecognized);
        
        BigDecimal totalDeferred = schedules.stream()
                .filter(s -> "Scheduled".equals(s.getStatus()))
                .map(RevenueRecognitionSchedule::getDeferredAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        summary.setTotalDeferred(totalDeferred);
        
        summary.setTotalRevenue(totalRecognized.add(totalDeferred));
        
        // Create breakdown
        List<RevenueBreakdownDTO> breakdown = schedules.stream()
                .collect(Collectors.groupingBy(
                        RevenueRecognitionSchedule::getRecognitionDate,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> {
                                    RevenueBreakdownDTO breakdownDTO = new RevenueBreakdownDTO();
                                    breakdownDTO.setPeriod(list.get(0).getRecognitionDate());
                                    
                                    BigDecimal recognized = list.stream()
                                            .filter(s -> "Recognized".equals(s.getStatus()))
                                            .map(RevenueRecognitionSchedule::getRecognizedAmount)
                                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                                    breakdownDTO.setRecognizedAmount(recognized);
                                    
                                    BigDecimal deferred = list.stream()
                                            .filter(s -> "Scheduled".equals(s.getStatus()))
                                            .map(RevenueRecognitionSchedule::getDeferredAmount)
                                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                                    breakdownDTO.setDeferredAmount(deferred);
                                    
                                    breakdownDTO.setScheduleCount(list.size());
                                    return breakdownDTO;
                                }
                        )
                ))
                .values()
                .stream()
                .sorted((a, b) -> a.getPeriod().compareTo(b.getPeriod()))
                .collect(Collectors.toList());
        
        summary.setBreakdown(breakdown);
        return summary;
    }
    
    public BigDecimal getTotalRecognizedRevenue(UUID accountId) {
        BigDecimal total = scheduleRepository.getTotalRecognizedRevenue(accountId);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    public BigDecimal getTotalDeferredRevenue(UUID accountId) {
        BigDecimal total = scheduleRepository.getTotalDeferredRevenue(accountId);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    private RevenueRecognitionRuleDTO convertRuleToDTO(RevenueRecognitionRule rule) {
        RevenueRecognitionRuleDTO dto = new RevenueRecognitionRuleDTO();
        dto.setId(rule.getId().toString());
        dto.setName(rule.getName());
        dto.setDescription(rule.getDescription());
        dto.setRecognitionType(rule.getRecognitionType());
        dto.setEntityType(rule.getEntityType());
        dto.setProductCategory(rule.getProductCategory());
        dto.setRecognitionPeriodMonths(rule.getRecognitionPeriodMonths());
        dto.setRecognitionPercentage(rule.getRecognitionPercentage());
        dto.setMilestoneCount(rule.getMilestoneCount());
        dto.setIsActive(rule.getIsActive());
        dto.setCreatedAt(rule.getCreatedAt());
        dto.setUpdatedAt(rule.getUpdatedAt());
        return dto;
    }
    
    private RevenueRecognitionRule convertRuleToEntity(RevenueRecognitionRuleDTO dto) {
        RevenueRecognitionRule rule = new RevenueRecognitionRule();
        updateRuleFromDTO(rule, dto);
        return rule;
    }
    
    private void updateRuleFromDTO(RevenueRecognitionRule rule, RevenueRecognitionRuleDTO dto) {
        if (dto.getName() != null) rule.setName(dto.getName());
        if (dto.getDescription() != null) rule.setDescription(dto.getDescription());
        if (dto.getRecognitionType() != null) rule.setRecognitionType(dto.getRecognitionType());
        if (dto.getEntityType() != null) rule.setEntityType(dto.getEntityType());
        if (dto.getProductCategory() != null) rule.setProductCategory(dto.getProductCategory());
        if (dto.getRecognitionPeriodMonths() != null) rule.setRecognitionPeriodMonths(dto.getRecognitionPeriodMonths());
        if (dto.getRecognitionPercentage() != null) rule.setRecognitionPercentage(dto.getRecognitionPercentage());
        if (dto.getMilestoneCount() != null) rule.setMilestoneCount(dto.getMilestoneCount());
        if (dto.getIsActive() != null) rule.setIsActive(dto.getIsActive());
    }
    
    private RevenueRecognitionScheduleDTO convertScheduleToDTO(RevenueRecognitionSchedule schedule) {
        RevenueRecognitionScheduleDTO dto = new RevenueRecognitionScheduleDTO();
        dto.setId(schedule.getId().toString());
        dto.setRecognitionRuleId(schedule.getRecognitionRule() != null ? schedule.getRecognitionRule().getId().toString() : null);
        dto.setEntityId(schedule.getEntityId().toString());
        dto.setEntityType(schedule.getEntityType());
        dto.setTotalAmount(schedule.getTotalAmount());
        dto.setRecognizedAmount(schedule.getRecognizedAmount());
        dto.setDeferredAmount(schedule.getDeferredAmount());
        dto.setRecognitionDate(schedule.getRecognitionDate());
        dto.setScheduledDate(schedule.getScheduledDate());
        dto.setPeriodNumber(schedule.getPeriodNumber());
        dto.setStatus(schedule.getStatus());
        dto.setRecognizedDate(schedule.getRecognizedDate());
        dto.setAccountId(schedule.getAccountId() != null ? schedule.getAccountId().toString() : null);
        dto.setCreatedAt(schedule.getCreatedAt());
        dto.setUpdatedAt(schedule.getUpdatedAt());
        return dto;
    }
}

