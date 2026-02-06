package com.mybuz.commission.controller;

import com.mybuz.commission.dto.*;
import com.mybuz.commission.service.CommissionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/commissions")
//@CrossOrigin(origins = "*")
public class CommissionController {
    
    @Autowired
    private CommissionService commissionService;
    
    // Commission Plan Endpoints
    @GetMapping("/plans")
    public ResponseEntity<List<CommissionPlanDTO>> getAllPlans() {
        return ResponseEntity.ok(commissionService.findAllPlans());
    }
    
    @GetMapping("/plans/{id}")
    public ResponseEntity<CommissionPlanDTO> getPlanById(@PathVariable UUID id) {
        return commissionService.findPlanById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/plans")
    public ResponseEntity<CommissionPlanDTO> createPlan(@Valid @RequestBody CommissionPlanDTO dto) {
        CommissionPlanDTO created = commissionService.createPlan(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/plans/{id}")
    public ResponseEntity<CommissionPlanDTO> updatePlan(@PathVariable UUID id, 
                                                         @Valid @RequestBody CommissionPlanDTO dto) {
        return commissionService.updatePlan(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    // Commission Calculation
    @PostMapping("/calculate")
    public ResponseEntity<CommissionDTO> calculateCommission(
            @RequestParam UUID userId,
            @RequestParam UUID entityId,
            @RequestParam String entityType,
            @RequestParam BigDecimal baseAmount,
            @RequestParam(required = false) String entityNumber,
            @RequestParam(required = false) UUID accountId,
            @RequestParam(required = false) UUID opportunityId) {
        try {
            CommissionDTO commission = commissionService.calculateCommission(
                    userId, entityId, entityType, baseAmount, entityNumber, accountId, opportunityId);
            return ResponseEntity.status(HttpStatus.CREATED).body(commission);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Commission Management
    @GetMapping
    public ResponseEntity<List<CommissionDTO>> getAllCommissions(
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) UUID entityId,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        if (userId != null && startDate != null && endDate != null) {
            return ResponseEntity.ok(commissionService.findByUserAndDateRange(userId, startDate, endDate));
        }
        
        if (userId != null) {
            return ResponseEntity.ok(commissionService.findByUser(userId));
        }
        
        if (entityId != null && entityType != null) {
            return ResponseEntity.ok(commissionService.findByEntity(entityId, entityType));
        }
        
        return ResponseEntity.ok(commissionService.findAllCommissions());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<CommissionDTO> getCommissionById(@PathVariable UUID id) {
        return commissionService.findCommissionById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PatchMapping("/{id}/status")
    public ResponseEntity<CommissionDTO> updateStatus(@PathVariable UUID id, 
                                                      @RequestParam String status) {
        return commissionService.updateStatus(id, status)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PatchMapping("/{id}/payment")
    public ResponseEntity<CommissionDTO> updatePayment(
            @PathVariable UUID id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate paymentDate,
            @RequestParam(required = false) String paymentReference) {
        return commissionService.updatePayment(id, paymentDate, paymentReference)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/summary")
    public ResponseEntity<CommissionSummaryDTO> getCommissionSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID userId) {
        CommissionSummaryDTO summary = commissionService.getCommissionSummary(startDate, endDate, userId);
        return ResponseEntity.ok(summary);
    }
    
    @GetMapping("/users/{userId}/total")
    public ResponseEntity<BigDecimal> getTotalCommissionByUser(
            @PathVariable UUID userId,
            @RequestParam(required = false) String status) {
        String statusParam = status != null ? status : "Paid";
        BigDecimal total = commissionService.getTotalCommissionByUser(userId, statusParam);
        return ResponseEntity.ok(total);
    }
}

