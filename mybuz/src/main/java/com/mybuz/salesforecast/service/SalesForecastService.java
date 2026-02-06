package com.mybuz.salesforecast.service;

import com.mybuz.salesforecast.dto.ForecastBreakdownDTO;
import com.mybuz.salesforecast.dto.ForecastSummaryDTO;
import com.mybuz.salesforecast.dto.SalesForecastDTO;
import com.mybuz.salesforecast.model.SalesForecast;
import com.mybuz.salesforecast.repository.SalesForecastRepository;
import org.springframework.beans.factory.annotation.Autowired;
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
public class SalesForecastService {
    
    @Autowired
    private SalesForecastRepository forecastRepository;
    
    public List<SalesForecastDTO> findAll() {
        return forecastRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<SalesForecastDTO> findById(UUID id) {
        return forecastRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }
    
    public List<SalesForecastDTO> findByUser(UUID userId) {
        return forecastRepository.findByUserIdAndDeletedAtIsNull(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<SalesForecastDTO> findByTerritory(UUID territoryId) {
        return forecastRepository.findByTerritoryIdAndDeletedAtIsNull(territoryId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<SalesForecastDTO> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return forecastRepository.findByForecastDateBetween(startDate, endDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<SalesForecastDTO> findByUserAndDateRange(UUID userId, LocalDate startDate, LocalDate endDate) {
        return forecastRepository.findByUserAndDateRange(userId, startDate, endDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public SalesForecastDTO create(SalesForecastDTO forecastDTO) {
        SalesForecast forecast = convertToEntity(forecastDTO);
        forecast = forecastRepository.save(forecast);
        return convertToDTO(forecast);
    }
    
    public Optional<SalesForecastDTO> update(UUID id, SalesForecastDTO forecastDTO) {
        return forecastRepository.findByIdAndDeletedAtIsNull(id).map(forecast -> {
            updateEntityFromDTO(forecast, forecastDTO);
            forecast = forecastRepository.save(forecast);
            return convertToDTO(forecast);
        });
    }
    
    public boolean delete(UUID id) {
        return forecastRepository.findByIdAndDeletedAtIsNull(id).map(forecast -> {
            forecast.setDeletedAt(LocalDateTime.now());
            forecastRepository.save(forecast);
            return true;
        }).orElse(false);
    }
    
    public ForecastSummaryDTO getForecastSummary(LocalDate startDate, LocalDate endDate, UUID userId, UUID territoryId) {
        List<SalesForecast> forecasts;
        
        if (userId != null) {
            forecasts = forecastRepository.findByUserAndDateRange(userId, startDate, endDate);
        } else if (territoryId != null) {
            forecasts = forecastRepository.findByTerritoryAndDateRange(territoryId, startDate, endDate);
        } else {
            forecasts = forecastRepository.findByForecastDateBetween(startDate, endDate);
        }
        
        ForecastSummaryDTO summary = new ForecastSummaryDTO();
        summary.setStartDate(startDate);
        summary.setEndDate(endDate);
        summary.setForecastCount(forecasts.size());
        
        BigDecimal totalPessimistic = forecasts.stream()
                .map(f -> f.getPessimisticAmount() != null ? f.getPessimisticAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalMostLikely = forecasts.stream()
                .map(f -> f.getMostLikelyAmount() != null ? f.getMostLikelyAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalOptimistic = forecasts.stream()
                .map(f -> f.getOptimisticAmount() != null ? f.getOptimisticAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalWeighted = forecasts.stream()
                .map(f -> f.getWeightedAmount() != null ? f.getWeightedAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalConfidence = forecasts.stream()
                .map(f -> f.getConfidenceLevel() != null ? f.getConfidenceLevel() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        summary.setTotalPessimistic(totalPessimistic);
        summary.setTotalMostLikely(totalMostLikely);
        summary.setTotalOptimistic(totalOptimistic);
        summary.setTotalWeighted(totalWeighted);
        summary.setTotalForecast(totalWeighted);
        
        if (forecasts.size() > 0) {
            BigDecimal avgConfidence = totalConfidence.divide(BigDecimal.valueOf(forecasts.size()), 2, RoundingMode.HALF_UP);
            summary.setAverageConfidence(avgConfidence);
        }
        
        // Create breakdown by period
        List<ForecastBreakdownDTO> breakdown = createBreakdown(forecasts);
        summary.setBreakdown(breakdown);
        
        return summary;
    }
    
    public SalesForecastDTO generateFromOpportunities(UUID userId, LocalDate forecastDate, String period) {
        // This would typically call the opportunity service to get opportunities
        // and calculate forecast based on opportunity amounts and probabilities
        // For now, this is a placeholder that would be implemented with service integration
        
        SalesForecastDTO forecast = new SalesForecastDTO();
        forecast.setUserId(userId != null ? userId.toString() : null);
        forecast.setForecastDate(forecastDate);
        forecast.setForecastPeriod(period);
        forecast.setForecastType("Opportunity-Based");
        forecast.setStatus("Draft");
        
        // Placeholder values - would be calculated from opportunities
        forecast.setMostLikelyAmount(BigDecimal.ZERO);
        forecast.setPessimisticAmount(BigDecimal.ZERO);
        forecast.setOptimisticAmount(BigDecimal.ZERO);
        forecast.setConfidenceLevel(BigDecimal.valueOf(50));
        
        return create(forecast);
    }
    
    private List<ForecastBreakdownDTO> createBreakdown(List<SalesForecast> forecasts) {
        // Group forecasts by date and calculate totals
        return forecasts.stream()
                .collect(Collectors.groupingBy(
                        SalesForecast::getForecastDate,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> {
                                    ForecastBreakdownDTO breakdown = new ForecastBreakdownDTO();
                                    breakdown.setPeriod(list.get(0).getForecastDate());
                                    breakdown.setCount(list.size());
                                    
                                    BigDecimal totalAmount = list.stream()
                                            .map(f -> f.getWeightedAmount() != null ? f.getWeightedAmount() : BigDecimal.ZERO)
                                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                                    breakdown.setAmount(totalAmount);
                                    
                                    BigDecimal totalConfidence = list.stream()
                                            .map(f -> f.getConfidenceLevel() != null ? f.getConfidenceLevel() : BigDecimal.ZERO)
                                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                                    if (list.size() > 0) {
                                        breakdown.setAverageConfidence(
                                                totalConfidence.divide(BigDecimal.valueOf(list.size()), 2, RoundingMode.HALF_UP));
                                    }
                                    
                                    return breakdown;
                                }
                        )
                ))
                .values()
                .stream()
                .sorted((a, b) -> a.getPeriod().compareTo(b.getPeriod()))
                .collect(Collectors.toList());
    }
    
    private SalesForecastDTO convertToDTO(SalesForecast forecast) {
        SalesForecastDTO dto = new SalesForecastDTO();
        dto.setId(forecast.getId().toString());
        dto.setForecastPeriod(forecast.getForecastPeriod());
        dto.setForecastDate(forecast.getForecastDate());
        dto.setForecastType(forecast.getForecastType());
        dto.setUserId(forecast.getUserId() != null ? forecast.getUserId().toString() : null);
        dto.setTerritoryId(forecast.getTerritoryId() != null ? forecast.getTerritoryId().toString() : null);
        dto.setAccountId(forecast.getAccountId() != null ? forecast.getAccountId().toString() : null);
        dto.setProductId(forecast.getProductId() != null ? forecast.getProductId().toString() : null);
        dto.setPessimisticAmount(forecast.getPessimisticAmount());
        dto.setMostLikelyAmount(forecast.getMostLikelyAmount());
        dto.setOptimisticAmount(forecast.getOptimisticAmount());
        dto.setWeightedAmount(forecast.getWeightedAmount());
        dto.setConfidenceLevel(forecast.getConfidenceLevel());
        dto.setProbability(forecast.getProbability());
        dto.setActualAmount(forecast.getActualAmount());
        dto.setVariance(forecast.getVariance());
        dto.setVariancePercent(forecast.getVariancePercent());
        dto.setStatus(forecast.getStatus());
        dto.setNotes(forecast.getNotes());
        dto.setCreatedAt(forecast.getCreatedAt());
        dto.setUpdatedAt(forecast.getUpdatedAt());
        return dto;
    }
    
    private SalesForecast convertToEntity(SalesForecastDTO dto) {
        SalesForecast forecast = new SalesForecast();
        updateEntityFromDTO(forecast, dto);
        return forecast;
    }
    
    private void updateEntityFromDTO(SalesForecast forecast, SalesForecastDTO dto) {
        if (dto.getForecastPeriod() != null) forecast.setForecastPeriod(dto.getForecastPeriod());
        if (dto.getForecastDate() != null) forecast.setForecastDate(dto.getForecastDate());
        if (dto.getForecastType() != null) forecast.setForecastType(dto.getForecastType());
        if (dto.getUserId() != null) forecast.setUserId(UUID.fromString(dto.getUserId()));
        if (dto.getTerritoryId() != null) forecast.setTerritoryId(UUID.fromString(dto.getTerritoryId()));
        if (dto.getAccountId() != null) forecast.setAccountId(UUID.fromString(dto.getAccountId()));
        if (dto.getProductId() != null) forecast.setProductId(UUID.fromString(dto.getProductId()));
        if (dto.getPessimisticAmount() != null) forecast.setPessimisticAmount(dto.getPessimisticAmount());
        if (dto.getMostLikelyAmount() != null) forecast.setMostLikelyAmount(dto.getMostLikelyAmount());
        if (dto.getOptimisticAmount() != null) forecast.setOptimisticAmount(dto.getOptimisticAmount());
        if (dto.getConfidenceLevel() != null) forecast.setConfidenceLevel(dto.getConfidenceLevel());
        if (dto.getProbability() != null) forecast.setProbability(dto.getProbability());
        if (dto.getActualAmount() != null) forecast.setActualAmount(dto.getActualAmount());
        if (dto.getStatus() != null) forecast.setStatus(dto.getStatus());
        if (dto.getNotes() != null) forecast.setNotes(dto.getNotes());
    }
}

