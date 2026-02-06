package com.mybuz.businesshours.service;

import com.mybuz.businesshours.dto.BusinessHoursCheckDTO;
import com.mybuz.businesshours.dto.BusinessHoursDTO;
import com.mybuz.businesshours.model.BusinessHours;
import com.mybuz.businesshours.model.Holiday;
import com.mybuz.businesshours.repository.BusinessHoursRepository;
import com.mybuz.businesshours.repository.HolidayRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class BusinessHoursService {
    
    @Autowired
    private BusinessHoursRepository businessHoursRepository;
    
    @Autowired
    private HolidayRepository holidayRepository;
    
    public List<BusinessHoursDTO> getBusinessHoursByEntityType(String entityType) {
        return businessHoursRepository.findByEntityTypeAndIsActiveTrueOrderByNameAsc(entityType)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<BusinessHoursDTO> getBusinessHoursByEntity(String entityType, String entityId) {
        return businessHoursRepository.findByEntityTypeAndEntityIdAndIsActiveTrue(entityType, entityId)
                .map(this::toDTO);
    }
    
    public Optional<BusinessHoursDTO> getDefaultBusinessHours() {
        return businessHoursRepository.findByIsDefaultTrueAndIsActiveTrue()
                .map(this::toDTO);
    }
    
    public BusinessHoursDTO createBusinessHours(BusinessHoursDTO dto) {
        // If setting as default, clear other defaults for this entity type
        if (dto.getIsDefault() != null && dto.getIsDefault()) {
            businessHoursRepository.clearDefaultForEntityType(
                dto.getEntityType() != null ? dto.getEntityType() : "GLOBAL"
            );
        }
        
        BusinessHours businessHours = toEntity(dto);
        businessHours = businessHoursRepository.save(businessHours);
        return toDTO(businessHours);
    }
    
    public Optional<BusinessHoursDTO> updateBusinessHours(UUID id, BusinessHoursDTO dto) {
        return businessHoursRepository.findById(id).map(existing -> {
            // If setting as default, clear other defaults
            if (dto.getIsDefault() != null && dto.getIsDefault() && !existing.getIsDefault()) {
                businessHoursRepository.clearDefaultForEntityType(
                    existing.getEntityType() != null ? existing.getEntityType() : "GLOBAL"
                );
            }
            
            existing.setName(dto.getName());
            existing.setDescription(dto.getDescription());
            existing.setTimezone(dto.getTimezone());
            existing.setMondayStart(dto.getMondayStart());
            existing.setMondayEnd(dto.getMondayEnd());
            existing.setTuesdayStart(dto.getTuesdayStart());
            existing.setTuesdayEnd(dto.getTuesdayEnd());
            existing.setWednesdayStart(dto.getWednesdayStart());
            existing.setWednesdayEnd(dto.getWednesdayEnd());
            existing.setThursdayStart(dto.getThursdayStart());
            existing.setThursdayEnd(dto.getThursdayEnd());
            existing.setFridayStart(dto.getFridayStart());
            existing.setFridayEnd(dto.getFridayEnd());
            existing.setSaturdayStart(dto.getSaturdayStart());
            existing.setSaturdayEnd(dto.getSaturdayEnd());
            existing.setSundayStart(dto.getSundayStart());
            existing.setSundayEnd(dto.getSundayEnd());
            existing.setIsActive(dto.getIsActive());
            existing.setIsDefault(dto.getIsDefault());
            
            existing = businessHoursRepository.save(existing);
            return toDTO(existing);
        });
    }
    
    public void deleteBusinessHours(UUID id) {
        businessHoursRepository.deleteById(id);
    }
    
    public BusinessHoursCheckDTO checkBusinessHours(String entityType, String entityId, LocalDateTime checkTime) {
        BusinessHoursCheckDTO result = new BusinessHoursCheckDTO();
        result.setCheckTime(checkTime);
        result.setEntityType(entityType);
        result.setEntityId(entityId);
        
        // Get business hours for entity or default
        Optional<BusinessHours> businessHoursOpt = businessHoursRepository
                .findByEntityTypeAndEntityIdAndIsActiveTrue(entityType, entityId);
        
        if (businessHoursOpt.isEmpty()) {
            businessHoursOpt = businessHoursRepository.findByIsDefaultTrueAndIsActiveTrue();
        }
        
        if (businessHoursOpt.isEmpty()) {
            result.setIsBusinessHours(false);
            result.setReason("No business hours configuration found");
            return result;
        }
        
        BusinessHours businessHours = businessHoursOpt.get();
        
        // Convert check time to business hours timezone
        ZoneId businessZone = ZoneId.of(businessHours.getTimezone());
        ZonedDateTime zonedCheckTime = checkTime.atZone(ZoneId.systemDefault())
                .withZoneSameInstant(businessZone);
        
        LocalDate checkDate = zonedCheckTime.toLocalDate();
        LocalTime checkTimeOfDay = zonedCheckTime.toLocalTime();
        DayOfWeek dayOfWeek = zonedCheckTime.getDayOfWeek();
        
        // Check if it's a holiday
        List<Holiday> holidays = holidayRepository.findApplicableHolidays(
            entityType, entityId, checkDate, checkDate
        );
        
        if (!holidays.isEmpty()) {
            result.setIsBusinessHours(false);
            result.setReason("Holiday: " + holidays.get(0).getName());
            result.setNextBusinessHour(calculateNextBusinessHour(businessHours, zonedCheckTime, entityType, entityId));
            return result;
        }
        
        // Check if it's within business hours for the day
        LocalTime startTime = businessHours.getStartTime(dayOfWeek);
        LocalTime endTime = businessHours.getEndTime(dayOfWeek);
        
        if (startTime == null || endTime == null) {
            result.setIsBusinessHours(false);
            result.setReason("Closed on " + dayOfWeek);
            result.setNextBusinessHour(calculateNextBusinessHour(businessHours, zonedCheckTime, entityType, entityId));
            return result;
        }
        
        boolean isWithinHours = !checkTimeOfDay.isBefore(startTime) && !checkTimeOfDay.isAfter(endTime);
        
        result.setIsBusinessHours(isWithinHours);
        if (!isWithinHours) {
            if (checkTimeOfDay.isBefore(startTime)) {
                result.setReason("Before business hours");
            } else {
                result.setReason("After business hours");
            }
            result.setNextBusinessHour(calculateNextBusinessHour(businessHours, zonedCheckTime, entityType, entityId));
        }
        
        return result;
    }
    
    private String calculateNextBusinessHour(BusinessHours businessHours, ZonedDateTime currentTime, 
                                            String entityType, String entityId) {
        // Simplified calculation - would need more complex logic for actual implementation
        return "Next business hour calculation";
    }
    
    private BusinessHoursDTO toDTO(BusinessHours businessHours) {
        BusinessHoursDTO dto = new BusinessHoursDTO();
        dto.setId(businessHours.getId());
        dto.setEntityType(businessHours.getEntityType());
        dto.setEntityId(businessHours.getEntityId());
        dto.setName(businessHours.getName());
        dto.setDescription(businessHours.getDescription());
        dto.setTimezone(businessHours.getTimezone());
        dto.setMondayStart(businessHours.getMondayStart());
        dto.setMondayEnd(businessHours.getMondayEnd());
        dto.setTuesdayStart(businessHours.getTuesdayStart());
        dto.setTuesdayEnd(businessHours.getTuesdayEnd());
        dto.setWednesdayStart(businessHours.getWednesdayStart());
        dto.setWednesdayEnd(businessHours.getWednesdayEnd());
        dto.setThursdayStart(businessHours.getThursdayStart());
        dto.setThursdayEnd(businessHours.getThursdayEnd());
        dto.setFridayStart(businessHours.getFridayStart());
        dto.setFridayEnd(businessHours.getFridayEnd());
        dto.setSaturdayStart(businessHours.getSaturdayStart());
        dto.setSaturdayEnd(businessHours.getSaturdayEnd());
        dto.setSundayStart(businessHours.getSundayStart());
        dto.setSundayEnd(businessHours.getSundayEnd());
        dto.setIsActive(businessHours.getIsActive());
        dto.setIsDefault(businessHours.getIsDefault());
        return dto;
    }
    
    private BusinessHours toEntity(BusinessHoursDTO dto) {
        BusinessHours businessHours = new BusinessHours();
        businessHours.setEntityType(dto.getEntityType());
        businessHours.setEntityId(dto.getEntityId());
        businessHours.setName(dto.getName());
        businessHours.setDescription(dto.getDescription());
        businessHours.setTimezone(dto.getTimezone());
        businessHours.setMondayStart(dto.getMondayStart());
        businessHours.setMondayEnd(dto.getMondayEnd());
        businessHours.setTuesdayStart(dto.getTuesdayStart());
        businessHours.setTuesdayEnd(dto.getTuesdayEnd());
        businessHours.setWednesdayStart(dto.getWednesdayStart());
        businessHours.setWednesdayEnd(dto.getWednesdayEnd());
        businessHours.setThursdayStart(dto.getThursdayStart());
        businessHours.setThursdayEnd(dto.getThursdayEnd());
        businessHours.setFridayStart(dto.getFridayStart());
        businessHours.setFridayEnd(dto.getFridayEnd());
        businessHours.setSaturdayStart(dto.getSaturdayStart());
        businessHours.setSaturdayEnd(dto.getSaturdayEnd());
        businessHours.setSundayStart(dto.getSundayStart());
        businessHours.setSundayEnd(dto.getSundayEnd());
        businessHours.setIsActive(dto.getIsActive());
        businessHours.setIsDefault(dto.getIsDefault());
        return businessHours;
    }
}

