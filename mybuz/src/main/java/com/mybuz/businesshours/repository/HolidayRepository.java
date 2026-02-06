package com.mybuz.businesshours.repository;

import com.mybuz.businesshours.model.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface HolidayRepository extends JpaRepository<Holiday, UUID> {
    
    List<Holiday> findByEntityTypeAndIsActiveTrueOrderByHolidayDateAsc(String entityType);
    
    @Query("SELECT h FROM Holiday h WHERE h.holidayDate BETWEEN :startDate AND :endDate AND h.isActive = true")
    List<Holiday> findHolidaysBetweenDates(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT h FROM Holiday h WHERE (h.entityType = :entityType AND h.entityId = :entityId) OR h.entityType = 'GLOBAL' AND h.isActive = true AND h.holidayDate BETWEEN :startDate AND :endDate")
    List<Holiday> findApplicableHolidays(@Param("entityType") String entityType, 
                                         @Param("entityId") String entityId,
                                         @Param("startDate") LocalDate startDate, 
                                         @Param("endDate") LocalDate endDate);
}

