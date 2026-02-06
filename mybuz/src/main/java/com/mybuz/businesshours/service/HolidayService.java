package com.mybuz.businesshours.service;

import com.mybuz.businesshours.dto.HolidayDTO;
import com.mybuz.businesshours.model.Holiday;
import com.mybuz.businesshours.repository.HolidayRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class HolidayService {
    
    @Autowired
    private HolidayRepository holidayRepository;
    
    public List<HolidayDTO> getHolidaysByEntityType(String entityType) {
        return holidayRepository.findByEntityTypeAndIsActiveTrueOrderByHolidayDateAsc(entityType)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public List<HolidayDTO> getHolidaysBetweenDates(LocalDate startDate, LocalDate endDate) {
        return holidayRepository.findHolidaysBetweenDates(startDate, endDate)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<HolidayDTO> getHolidayById(UUID id) {
        return holidayRepository.findById(id)
                .map(this::toDTO);
    }
    
    public HolidayDTO createHoliday(HolidayDTO dto) {
        Holiday holiday = toEntity(dto);
        holiday = holidayRepository.save(holiday);
        return toDTO(holiday);
    }
    
    public Optional<HolidayDTO> updateHoliday(UUID id, HolidayDTO dto) {
        return holidayRepository.findById(id).map(existing -> {
            existing.setName(dto.getName());
            existing.setDescription(dto.getDescription());
            existing.setHolidayDate(dto.getHolidayDate());
            existing.setIsRecurring(dto.getIsRecurring());
            existing.setEntityType(dto.getEntityType());
            existing.setEntityId(dto.getEntityId());
            existing.setIsActive(dto.getIsActive());
            
            existing = holidayRepository.save(existing);
            return toDTO(existing);
        });
    }
    
    public void deleteHoliday(UUID id) {
        holidayRepository.deleteById(id);
    }
    
    private HolidayDTO toDTO(Holiday holiday) {
        HolidayDTO dto = new HolidayDTO();
        dto.setId(holiday.getId());
        dto.setName(holiday.getName());
        dto.setDescription(holiday.getDescription());
        dto.setHolidayDate(holiday.getHolidayDate());
        dto.setIsRecurring(holiday.getIsRecurring());
        dto.setEntityType(holiday.getEntityType());
        dto.setEntityId(holiday.getEntityId());
        dto.setIsActive(holiday.getIsActive());
        return dto;
    }
    
    private Holiday toEntity(HolidayDTO dto) {
        Holiday holiday = new Holiday();
        holiday.setName(dto.getName());
        holiday.setDescription(dto.getDescription());
        holiday.setHolidayDate(dto.getHolidayDate());
        holiday.setIsRecurring(dto.getIsRecurring());
        holiday.setEntityType(dto.getEntityType());
        holiday.setEntityId(dto.getEntityId());
        holiday.setIsActive(dto.getIsActive());
        return holiday;
    }
}

