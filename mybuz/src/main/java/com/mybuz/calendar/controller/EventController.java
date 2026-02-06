package com.mybuz.calendar.controller;

import com.mybuz.calendar.dto.EventDTO;
import com.mybuz.calendar.service.EventService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/events")
//@CrossOrigin(origins = "*")
public class EventController {
    
    @Autowired
    private EventService eventService;
    
    @GetMapping
    public ResponseEntity<List<EventDTO>> getAllEvents(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        
        if (start != null && end != null) {
            return ResponseEntity.ok(eventService.findByDateRange(start, end));
        }
        
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(eventService.search(search));
        }
        
        if (status != null && !status.isEmpty()) {
            return ResponseEntity.ok(eventService.findByStatus(status));
        }
        
        if (eventType != null && !eventType.isEmpty()) {
            return ResponseEntity.ok(eventService.findByEventType(eventType));
        }
        
        return ResponseEntity.ok(eventService.findAll());
    }
    
    @GetMapping("/upcoming")
    public ResponseEntity<List<EventDTO>> getUpcomingEvents(
            @RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(eventService.getUpcomingEvents(days));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<EventDTO> getEventById(@PathVariable UUID id) {
        return eventService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/organizer/{organizerId}")
    public ResponseEntity<List<EventDTO>> getEventsByOrganizer(@PathVariable UUID organizerId) {
        return ResponseEntity.ok(eventService.findByOrganizer(organizerId));
    }
    
    @GetMapping("/related/{module}/{relatedId}")
    public ResponseEntity<List<EventDTO>> getEventsByRelatedEntity(
            @PathVariable String module,
            @PathVariable UUID relatedId) {
        return ResponseEntity.ok(eventService.findByRelatedEntity(module, relatedId));
    }
    
    @PostMapping
    public ResponseEntity<EventDTO> createEvent(@Valid @RequestBody EventDTO eventDTO) {
        EventDTO created = eventService.create(eventDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<EventDTO> updateEvent(@PathVariable UUID id,
                                                  @Valid @RequestBody EventDTO eventDTO) {
        return eventService.update(id, eventDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable UUID id) {
        if (eventService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

