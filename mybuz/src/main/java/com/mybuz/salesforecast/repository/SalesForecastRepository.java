package com.mybuz.salesforecast.repository;

import com.mybuz.salesforecast.model.SalesForecast;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SalesForecastRepository extends JpaRepository<SalesForecast, UUID> {
    
    Optional<SalesForecast> findByIdAndDeletedAtIsNull(UUID id);
    
    List<SalesForecast> findByDeletedAtIsNull();
    
    List<SalesForecast> findByUserIdAndDeletedAtIsNull(UUID userId);
    
    List<SalesForecast> findByTerritoryIdAndDeletedAtIsNull(UUID territoryId);
    
    List<SalesForecast> findByAccountIdAndDeletedAtIsNull(UUID accountId);
    
    List<SalesForecast> findByForecastPeriodAndDeletedAtIsNull(String forecastPeriod);
    
    List<SalesForecast> findByForecastTypeAndDeletedAtIsNull(String forecastType);
    
    List<SalesForecast> findByStatusAndDeletedAtIsNull(String status);
    
    @Query("SELECT sf FROM SalesForecast sf WHERE sf.forecastDate BETWEEN :startDate AND :endDate " +
           "AND sf.deletedAt IS NULL")
    List<SalesForecast> findByForecastDateBetween(@Param("startDate") LocalDate startDate, 
                                                   @Param("endDate") LocalDate endDate);
    
    @Query("SELECT sf FROM SalesForecast sf WHERE sf.userId = :userId " +
           "AND sf.forecastDate BETWEEN :startDate AND :endDate " +
           "AND sf.deletedAt IS NULL")
    List<SalesForecast> findByUserAndDateRange(@Param("userId") UUID userId,
                                                @Param("startDate") LocalDate startDate,
                                                @Param("endDate") LocalDate endDate);
    
    @Query("SELECT sf FROM SalesForecast sf WHERE sf.territoryId = :territoryId " +
           "AND sf.forecastDate BETWEEN :startDate AND :endDate " +
           "AND sf.deletedAt IS NULL")
    List<SalesForecast> findByTerritoryAndDateRange(@Param("territoryId") UUID territoryId,
                                                     @Param("startDate") LocalDate startDate,
                                                     @Param("endDate") LocalDate endDate);
    
    @Query("SELECT SUM(sf.weightedAmount) FROM SalesForecast sf WHERE sf.forecastDate BETWEEN :startDate AND :endDate " +
           "AND sf.deletedAt IS NULL")
    java.math.BigDecimal getTotalForecastAmount(@Param("startDate") LocalDate startDate,
                                                @Param("endDate") LocalDate endDate);
}

