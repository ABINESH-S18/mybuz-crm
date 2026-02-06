package com.mybuz.calendar.service;

import com.mybuz.calendar.dto.EventDTO;
import com.mybuz.calendar.model.Event;
import com.mybuz.calendar.repository.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class EventService {
    
    @Autowired
    private EventRepository eventRepository;
    
    public List<EventDTO> findAll() {
        return eventRepository.findByDeletedAtIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<EventDTO> findById(UUID id) {
        return eventRepository.findByIdAndDeletedAtIsNull(id)
                .map(this::convertToDTO);
    }
    
    public List<EventDTO> findByDateRange(LocalDateTime start, LocalDateTime end) {
        return eventRepository.findByDateRange(start, end).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<EventDTO> findByOrganizer(UUID organizerId) {
        return eventRepository.findByOrganizerId(organizerId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<EventDTO> findByRelatedEntity(String module, UUID relatedId) {
        return eventRepository.findByRelatedEntity(module, relatedId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<EventDTO> search(String searchTerm) {
        return eventRepository.searchEvents(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<EventDTO> findByStatus(String status) {
        return eventRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<EventDTO> findByEventType(String eventType) {
        return eventRepository.findByEventType(eventType).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<EventDTO> findRecurringEvents() {
        return eventRepository.findRecurringEvents().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public EventDTO create(EventDTO eventDTO) {
        Event event = convertToEntity(eventDTO);
        event = eventRepository.save(event);
        return convertToDTO(event);
    }
    
    public Optional<EventDTO> update(UUID id, EventDTO eventDTO) {
        return eventRepository.findByIdAndDeletedAtIsNull(id).map(event -> {
            updateEntityFromDTO(event, eventDTO);
            event = eventRepository.save(event);
            return convertToDTO(event);
        });
    }
    
    public boolean delete(UUID id) {
        return eventRepository.findByIdAndDeletedAtIsNull(id).map(event -> {
            event.setDeletedAt(LocalDateTime.now());
            eventRepository.save(event);
            return true;
        }).orElse(false);
    }
    
    public List<EventDTO> getUpcomingEvents(int days) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end = now.plusDays(days);
        return findByDateRange(now, end);
    }
    
    private EventDTO convertToDTO(Event event) {
        EventDTO dto = new EventDTO();
        dto.setId(event.getId().toString());
        dto.setTitle(event.getTitle());
        dto.setDescription(event.getDescription());
        dto.setStartDate(event.getStartDate());
        dto.setEndDate(event.getEndDate());
        dto.setAllDay(event.getAllDay());
        dto.setLocation(event.getLocation());
        dto.setEventType(event.getEventType());
        dto.setStatus(event.getStatus());
        dto.setReminderMinutes(event.getReminderMinutes());
        dto.setReminderSent(event.getReminderSent());
        dto.setRecurring(event.getRecurring());
        dto.setRecurrencePattern(event.getRecurrencePattern());
        dto.setRecurrenceEndDate(event.getRecurrenceEndDate());
        dto.setParentEventId(event.getParentEventId() != null ? event.getParentEventId().toString() : null);
        dto.setOrganizerId(event.getOrganizerId() != null ? event.getOrganizerId().toString() : null);
        dto.setRelatedModule(event.getRelatedModule());
        dto.setRelatedId(event.getRelatedId() != null ? event.getRelatedId().toString() : null);
        dto.setAttendees(event.getAttendees());
        dto.setCreatedAt(event.getCreatedAt());
        dto.setUpdatedAt(event.getUpdatedAt());
        return dto;
    }
    
    private Event convertToEntity(EventDTO dto) {
        Event event = new Event();
        updateEntityFromDTO(event, dto);
        return event;
    }
    
    private void updateEntityFromDTO(Event event, EventDTO dto) {
        if (dto.getTitle() != null) event.setTitle(dto.getTitle());
        if (dto.getDescription() != null) event.setDescription(dto.getDescription());
        if (dto.getStartDate() != null) event.setStartDate(dto.getStartDate());
        if (dto.getEndDate() != null) event.setEndDate(dto.getEndDate());
        if (dto.getAllDay() != null) event.setAllDay(dto.getAllDay());
        if (dto.getLocation() != null) event.setLocation(dto.getLocation());
        if (dto.getEventType() != null) event.setEventType(dto.getEventType());
        if (dto.getStatus() != null) event.setStatus(dto.getStatus());
        if (dto.getReminderMinutes() != null) event.setReminderMinutes(dto.getReminderMinutes());
        if (dto.getReminderSent() != null) event.setReminderSent(dto.getReminderSent());
        if (dto.getRecurring() != null) event.setRecurring(dto.getRecurring());
        if (dto.getRecurrencePattern() != null) event.setRecurrencePattern(dto.getRecurrencePattern());
        if (dto.getRecurrenceEndDate() != null) event.setRecurrenceEndDate(dto.getRecurrenceEndDate());
        if (dto.getParentEventId() != null) event.setParentEventId(UUID.fromString(dto.getParentEventId()));
        if (dto.getOrganizerId() != null) event.setOrganizerId(UUID.fromString(dto.getOrganizerId()));
        if (dto.getRelatedModule() != null) event.setRelatedModule(dto.getRelatedModule());
        if (dto.getRelatedId() != null) event.setRelatedId(UUID.fromString(dto.getRelatedId()));
        if (dto.getAttendees() != null) event.setAttendees(dto.getAttendees());
    }
}

