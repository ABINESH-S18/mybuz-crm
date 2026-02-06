package com.mybuz.businesshours.controller;

import com.mybuz.businesshours.dto.HolidayDTO;
import com.mybuz.businesshours.service.HolidayService;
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
@RequestMapping("/api/holidays")
//@CrossOrigin(origins = "*")
public class HolidayController {
    
    @Autowired
    private HolidayService holidayService;
    
    @GetMapping("/entity/{entityType}")
    public ResponseEntity<List<HolidayDTO>> getHolidaysByEntityType(@PathVariable String entityType) {
        return ResponseEntity.ok(holidayService.getHolidaysByEntityType(entityType));
    }
    
    @GetMapping("/range")
    public ResponseEntity<List<HolidayDTO>> getHolidaysBetweenDates(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(holidayService.getHolidaysBetweenDates(startDate, endDate));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<HolidayDTO> getHolidayById(@PathVariable UUID id) {
        return holidayService.getHolidayById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<HolidayDTO> createHoliday(@Valid @RequestBody HolidayDTO dto) {
        HolidayDTO created = holidayService.createHoliday(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<HolidayDTO> updateHoliday(
            @PathVariable UUID id,
            @Valid @RequestBody HolidayDTO dto) {
        return holidayService.updateHoliday(id, dto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHoliday(@PathVariable UUID id) {
        holidayService.deleteHoliday(id);
        return ResponseEntity.noContent().build();
    }
}

