package com.mybuz.salesforecast.controller;

import com.mybuz.salesforecast.dto.ForecastSummaryDTO;
import com.mybuz.salesforecast.dto.SalesForecastDTO;
import com.mybuz.salesforecast.service.SalesForecastService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sales-forecasts")
//@CrossOrigin(origins = "*")
public class SalesForecastController {
    
    @Autowired
    private SalesForecastService forecastService;
    
    @GetMapping
    public ResponseEntity<List<SalesForecastDTO>> getAllForecasts(
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) UUID territoryId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        if (userId != null && startDate != null && endDate != null) {
            return ResponseEntity.ok(forecastService.findByUserAndDateRange(userId, startDate, endDate));
        }
        
        if (userId != null) {
            return ResponseEntity.ok(forecastService.findByUser(userId));
        }
        
        if (territoryId != null) {
            return ResponseEntity.ok(forecastService.findByTerritory(territoryId));
        }
        
        if (startDate != null && endDate != null) {
            return ResponseEntity.ok(forecastService.findByDateRange(startDate, endDate));
        }
        
        return ResponseEntity.ok(forecastService.findAll());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<SalesForecastDTO> getForecastById(@PathVariable UUID id) {
        return forecastService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/summary")
    public ResponseEntity<ForecastSummaryDTO> getForecastSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) UUID territoryId) {
        ForecastSummaryDTO summary = forecastService.getForecastSummary(startDate, endDate, userId, territoryId);
        return ResponseEntity.ok(summary);
    }
    
    @PostMapping
    public ResponseEntity<SalesForecastDTO> createForecast(@Valid @RequestBody SalesForecastDTO forecastDTO) {
        SalesForecastDTO created = forecastService.create(forecastDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PostMapping("/generate-from-opportunities")
    public ResponseEntity<SalesForecastDTO> generateFromOpportunities(
            @RequestParam(required = false) UUID userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate forecastDate,
            @RequestParam String period) {
        SalesForecastDTO forecast = forecastService.generateFromOpportunities(userId, forecastDate, period);
        return ResponseEntity.status(HttpStatus.CREATED).body(forecast);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<SalesForecastDTO> updateForecast(@PathVariable UUID id, 
                                                          @Valid @RequestBody SalesForecastDTO forecastDTO) {
        return forecastService.update(id, forecastDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteForecast(@PathVariable UUID id) {
        if (forecastService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

