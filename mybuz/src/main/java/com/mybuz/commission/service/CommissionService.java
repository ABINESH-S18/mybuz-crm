package com.mybuz.commission.service;

import com.mybuz.commission.dto.*;
import com.mybuz.commission.model.Commission;
import com.mybuz.commission.model.CommissionPlan;
import com.mybuz.commission.model.CommissionTier;
import com.mybuz.commission.repository.CommissionPlanRepository;
import com.mybuz.commission.repository.CommissionRepository;
import com.mybuz.commission.repository.CommissionTierRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class CommissionService {
    
    @Autowired
    private CommissionPlanRepository planRepository;
    
    @Autowired
    private CommissionTierRepository tierRepository;
    
    @Autowired
    private CommissionRepository commissionRepository;
    
    // Commission Plan Management
    public List<CommissionPlanDTO> findAllPlans() {
        return planRepository.findByDeletedAtIsNull().stream()
                .map(this::convertPlanToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<CommissionPlanDTO> findPlanById(UUID id) {
        return planRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertPlanToDTO);
    }
    
    public CommissionPlanDTO createPlan(CommissionPlanDTO dto) {
        CommissionPlan plan = convertPlanToEntity(dto);
        plan = planRepository.save(plan);
        
        // Save tiers if provided
        if (dto.getTiers() != null && !dto.getTiers().isEmpty()) {
            for (CommissionTierDTO tierDTO : dto.getTiers()) {
                CommissionTier tier = convertTierToEntity(tierDTO);
                tier.setCommissionPlan(plan);
                tierRepository.save(tier);
            }
        }
        
        return convertPlanToDTO(plan);
    }
    
    public Optional<CommissionPlanDTO> updatePlan(UUID id, CommissionPlanDTO dto) {
        return planRepository.findByIdAndDeletedAtIsNull(id).map(plan -> {
            updatePlanFromDTO(plan, dto);
            plan = planRepository.save(plan);
            return convertPlanToDTO(plan);
        });
    }
    
    // Commission Calculation
    public CommissionDTO calculateCommission(UUID userId, UUID entityId, String entityType, 
                                             BigDecimal baseAmount, String entityNumber, UUID accountId, UUID opportunityId) {
        // Find active commission plan for user (simplified - in real scenario, get from user assignment)
        List<CommissionPlan> activePlans = planRepository.findByIsActiveTrueAndDeletedAtIsNull();
        if (activePlans.isEmpty()) {
            throw new RuntimeException("No active commission plan found");
        }
        
        CommissionPlan plan = activePlans.get(0); // Use first active plan (in real scenario, match to user)
        BigDecimal commissionAmount = calculateCommissionAmount(plan, baseAmount);
        BigDecimal commissionRate = getCommissionRate(plan, baseAmount);
        Integer tierNumber = getTierNumber(plan, baseAmount);
        
        // Determine period
        LocalDate today = LocalDate.now();
        String period = "Monthly"; // Default
        LocalDate periodStart = today.withDayOfMonth(1);
        LocalDate periodEnd = today.withDayOfMonth(today.lengthOfMonth());
        
        Commission commission = new Commission();
        commission.setUserId(userId);
        commission.setCommissionPlanId(plan.getId());
        commission.setEntityType(entityType);
        commission.setEntityId(entityId);
        commission.setEntityNumber(entityNumber);
        commission.setBaseAmount(baseAmount);
        commission.setCommissionRate(commissionRate);
        commission.setCommissionAmount(commissionAmount);
        commission.setTierNumber(tierNumber);
        commission.setCommissionDate(today);
        commission.setPeriod(period);
        commission.setPeriodStartDate(periodStart);
        commission.setPeriodEndDate(periodEnd);
        commission.setStatus("Pending");
        commission.setAccountId(accountId);
        commission.setOpportunityId(opportunityId);
        
        commission = commissionRepository.save(commission);
        return convertCommissionToDTO(commission);
    }
    
    private BigDecimal calculateCommissionAmount(CommissionPlan plan, BigDecimal baseAmount) {
        switch (plan.getPlanType()) {
            case "Fixed":
                return plan.getFixedAmount() != null ? plan.getFixedAmount() : BigDecimal.ZERO;
                
            case "Percentage":
                BigDecimal rate = plan.getBaseCommissionRate() != null ? 
                        plan.getBaseCommissionRate() : BigDecimal.ZERO;
                return baseAmount.multiply(rate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                
            case "Tiered":
                Optional<CommissionTier> tier = tierRepository.findTierForAmount(plan.getId(), baseAmount);
                if (tier.isPresent()) {
                    CommissionTier t = tier.get();
                    if (t.getFixedCommission() != null) {
                        return t.getFixedCommission();
                    } else {
                        return baseAmount.multiply(t.getCommissionRate())
                                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                    }
                }
                // Fallback to base rate
                BigDecimal baseRate = plan.getBaseCommissionRate() != null ? 
                        plan.getBaseCommissionRate() : BigDecimal.ZERO;
                return baseAmount.multiply(baseRate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                
            case "Quota-Based":
                // Simplified - in real scenario, check quota achievement
                BigDecimal quotaRate = plan.getBaseCommissionRate() != null ? 
                        plan.getBaseCommissionRate() : BigDecimal.ZERO;
                return baseAmount.multiply(quotaRate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                
            default:
                return BigDecimal.ZERO;
        }
    }
    
    private BigDecimal getCommissionRate(CommissionPlan plan, BigDecimal baseAmount) {
        if ("Tiered".equals(plan.getPlanType())) {
            Optional<CommissionTier> tier = tierRepository.findTierForAmount(plan.getId(), baseAmount);
            if (tier.isPresent()) {
                return tier.get().getCommissionRate();
            }
        }
        return plan.getBaseCommissionRate() != null ? plan.getBaseCommissionRate() : BigDecimal.ZERO;
    }
    
    private Integer getTierNumber(CommissionPlan plan, BigDecimal baseAmount) {
        if ("Tiered".equals(plan.getPlanType())) {
            Optional<CommissionTier> tier = tierRepository.findTierForAmount(plan.getId(), baseAmount);
            if (tier.isPresent()) {
                return tier.get().getTierNumber();
            }
        }
        return null;
    }
    
    // Commission Management
    public List<CommissionDTO> findAllCommissions() {
        return commissionRepository.findByDeletedAtIsNull().stream()
                .map(this::convertCommissionToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<CommissionDTO> findCommissionById(UUID id) {
        return commissionRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertCommissionToDTO);
    }
    
    public List<CommissionDTO> findByUser(UUID userId) {
        return commissionRepository.findByUserIdAndDeletedAtIsNull(userId).stream()
                .map(this::convertCommissionToDTO)
                .collect(Collectors.toList());
    }
    
    public List<CommissionDTO> findByUserAndDateRange(UUID userId, LocalDate startDate, LocalDate endDate) {
        return commissionRepository.findByUserIdAndDateRange(userId, startDate, endDate).stream()
                .map(this::convertCommissionToDTO)
                .collect(Collectors.toList());
    }
    
    public List<CommissionDTO> findByEntity(UUID entityId, String entityType) {
        return commissionRepository.findByEntityIdAndEntityTypeAndDeletedAtIsNull(entityId, entityType).stream()
                .map(this::convertCommissionToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<CommissionDTO> updateStatus(UUID id, String status) {
        return commissionRepository.findByIdAndDeletedAtIsNull(id).map(commission -> {
            commission.setStatus(status);
            if ("Paid".equals(status)) {
                commission.setPaymentDate(LocalDate.now());
            }
            commission = commissionRepository.save(commission);
            return convertCommissionToDTO(commission);
        });
    }
    
    public Optional<CommissionDTO> updatePayment(UUID id, LocalDate paymentDate, String paymentReference) {
        return commissionRepository.findByIdAndDeletedAtIsNull(id).map(commission -> {
            commission.setPaymentDate(paymentDate);
            commission.setPaymentReference(paymentReference);
            commission.setStatus("Paid");
            commission = commissionRepository.save(commission);
            return convertCommissionToDTO(commission);
        });
    }
    
    public CommissionSummaryDTO getCommissionSummary(LocalDate startDate, LocalDate endDate, UUID userId) {
        List<Commission> commissions;
        
        if (userId != null) {
            commissions = commissionRepository.findByUserIdAndDateRange(userId, startDate, endDate);
        } else {
            commissions = commissionRepository.findByDeletedAtIsNull().stream()
                    .filter(c -> c.getCommissionDate().isAfter(startDate.minusDays(1)) && 
                                c.getCommissionDate().isBefore(endDate.plusDays(1)))
                    .collect(Collectors.toList());
        }
        
        CommissionSummaryDTO summary = new CommissionSummaryDTO();
        summary.setStartDate(startDate);
        summary.setEndDate(endDate);
        summary.setCommissionCount(commissions.size());
        
        BigDecimal totalCommission = commissions.stream()
                .map(Commission::getCommissionAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        summary.setTotalCommission(totalCommission);
        
        BigDecimal totalPending = commissions.stream()
                .filter(c -> "Pending".equals(c.getStatus()))
                .map(Commission::getCommissionAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        summary.setTotalPending(totalPending);
        
        BigDecimal totalApproved = commissions.stream()
                .filter(c -> "Approved".equals(c.getStatus()))
                .map(Commission::getCommissionAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        summary.setTotalApproved(totalApproved);
        
        BigDecimal totalPaid = commissions.stream()
                .filter(c -> "Paid".equals(c.getStatus()))
                .map(Commission::getCommissionAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        summary.setTotalPaid(totalPaid);
        
        // By status
        Map<String, BigDecimal> byStatus = commissions.stream()
                .collect(Collectors.groupingBy(
                        Commission::getStatus,
                        Collectors.reducing(BigDecimal.ZERO, Commission::getCommissionAmount, BigDecimal::add)
                ));
        summary.setCommissionByStatus(byStatus);
        
        // By period
        Map<String, BigDecimal> byPeriod = commissions.stream()
                .filter(c -> c.getPeriod() != null)
                .collect(Collectors.groupingBy(
                        Commission::getPeriod,
                        Collectors.reducing(BigDecimal.ZERO, Commission::getCommissionAmount, BigDecimal::add)
                ));
        summary.setCommissionByPeriod(byPeriod);
        
        return summary;
    }
    
    public BigDecimal getTotalCommissionByUser(UUID userId, String status) {
        BigDecimal total = commissionRepository.getTotalCommissionByUserAndStatus(userId, status);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    // DTO Conversions
    private CommissionPlanDTO convertPlanToDTO(CommissionPlan plan) {
        CommissionPlanDTO dto = new CommissionPlanDTO();
        dto.setId(plan.getId().toString());
        dto.setName(plan.getName());
        dto.setDescription(plan.getDescription());
        dto.setPlanType(plan.getPlanType());
        dto.setBaseCommissionRate(plan.getBaseCommissionRate());
        dto.setFixedAmount(plan.getFixedAmount());
        dto.setQuotaAmount(plan.getQuotaAmount());
        dto.setQuotaPeriod(plan.getQuotaPeriod());
        dto.setIsActive(plan.getIsActive());
        dto.setValidFrom(plan.getValidFrom());
        dto.setValidTo(plan.getValidTo());
        dto.setCreatedAt(plan.getCreatedAt());
        dto.setUpdatedAt(plan.getUpdatedAt());
        
        if (plan.getTiers() != null) {
            dto.setTiers(plan.getTiers().stream()
                    .map(this::convertTierToDTO)
                    .collect(Collectors.toList()));
        }
        
        return dto;
    }
    
    private CommissionPlan convertPlanToEntity(CommissionPlanDTO dto) {
        CommissionPlan plan = new CommissionPlan();
        updatePlanFromDTO(plan, dto);
        return plan;
    }
    
    private void updatePlanFromDTO(CommissionPlan plan, CommissionPlanDTO dto) {
        if (dto.getName() != null) plan.setName(dto.getName());
        if (dto.getDescription() != null) plan.setDescription(dto.getDescription());
        if (dto.getPlanType() != null) plan.setPlanType(dto.getPlanType());
        if (dto.getBaseCommissionRate() != null) plan.setBaseCommissionRate(dto.getBaseCommissionRate());
        if (dto.getFixedAmount() != null) plan.setFixedAmount(dto.getFixedAmount());
        if (dto.getQuotaAmount() != null) plan.setQuotaAmount(dto.getQuotaAmount());
        if (dto.getQuotaPeriod() != null) plan.setQuotaPeriod(dto.getQuotaPeriod());
        if (dto.getIsActive() != null) plan.setIsActive(dto.getIsActive());
        if (dto.getValidFrom() != null) plan.setValidFrom(dto.getValidFrom());
        if (dto.getValidTo() != null) plan.setValidTo(dto.getValidTo());
    }
    
    private CommissionTierDTO convertTierToDTO(CommissionTier tier) {
        CommissionTierDTO dto = new CommissionTierDTO();
        dto.setId(tier.getId().toString());
        dto.setCommissionPlanId(tier.getCommissionPlan().getId().toString());
        dto.setTierNumber(tier.getTierNumber());
        dto.setMinAmount(tier.getMinAmount());
        dto.setMaxAmount(tier.getMaxAmount());
        dto.setCommissionRate(tier.getCommissionRate());
        dto.setFixedCommission(tier.getFixedCommission());
        return dto;
    }
    
    private CommissionTier convertTierToEntity(CommissionTierDTO dto) {
        CommissionTier tier = new CommissionTier();
        tier.setTierNumber(dto.getTierNumber());
        tier.setMinAmount(dto.getMinAmount());
        tier.setMaxAmount(dto.getMaxAmount());
        tier.setCommissionRate(dto.getCommissionRate());
        tier.setFixedCommission(dto.getFixedCommission());
        return tier;
    }
    
    private CommissionDTO convertCommissionToDTO(Commission commission) {
        CommissionDTO dto = new CommissionDTO();
        dto.setId(commission.getId().toString());
        dto.setUserId(commission.getUserId().toString());
        dto.setCommissionPlanId(commission.getCommissionPlanId() != null ? commission.getCommissionPlanId().toString() : null);
        dto.setEntityType(commission.getEntityType());
        dto.setEntityId(commission.getEntityId().toString());
        dto.setEntityNumber(commission.getEntityNumber());
        dto.setBaseAmount(commission.getBaseAmount());
        dto.setCommissionRate(commission.getCommissionRate());
        dto.setCommissionAmount(commission.getCommissionAmount());
        dto.setTierNumber(commission.getTierNumber());
        dto.setCommissionDate(commission.getCommissionDate());
        dto.setPeriod(commission.getPeriod());
        dto.setPeriodStartDate(commission.getPeriodStartDate());
        dto.setPeriodEndDate(commission.getPeriodEndDate());
        dto.setStatus(commission.getStatus());
        dto.setPaymentDate(commission.getPaymentDate());
        dto.setPaymentReference(commission.getPaymentReference());
        dto.setAccountId(commission.getAccountId() != null ? commission.getAccountId().toString() : null);
        dto.setOpportunityId(commission.getOpportunityId() != null ? commission.getOpportunityId().toString() : null);
        dto.setNotes(commission.getNotes());
        dto.setCreatedAt(commission.getCreatedAt());
        dto.setUpdatedAt(commission.getUpdatedAt());
        return dto;
    }
}

