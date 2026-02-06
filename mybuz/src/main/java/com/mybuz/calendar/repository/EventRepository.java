package com.mybuz.calendar.repository;

import com.mybuz.calendar.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EventRepository extends JpaRepository<Event, UUID> {
    
    Optional<Event> findByIdAndDeletedAtIsNull(UUID id);
    
    List<Event> findByDeletedAtIsNull();
    
    @Query("SELECT e FROM Event e WHERE e.deletedAt IS NULL AND " +
           "e.startDate >= :start AND e.startDate <= :end")
    List<Event> findByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Query("SELECT e FROM Event e WHERE e.deletedAt IS NULL AND " +
           "e.organizerId = :organizerId")
    List<Event> findByOrganizerId(@Param("organizerId") UUID organizerId);
    
    @Query("SELECT e FROM Event e WHERE e.deletedAt IS NULL AND " +
           "e.relatedModule = :module AND e.relatedId = :relatedId")
    List<Event> findByRelatedEntity(@Param("module") String module, @Param("relatedId") UUID relatedId);
    
    @Query("SELECT e FROM Event e WHERE e.deletedAt IS NULL AND " +
           "(LOWER(e.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(e.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Event> searchEvents(@Param("search") String search);
    
    @Query("SELECT e FROM Event e WHERE e.deletedAt IS NULL AND e.status = :status")
    List<Event> findByStatus(@Param("status") String status);
    
    @Query("SELECT e FROM Event e WHERE e.deletedAt IS NULL AND e.eventType = :eventType")
    List<Event> findByEventType(@Param("eventType") String eventType);
    
    @Query("SELECT e FROM Event e WHERE e.deletedAt IS NULL AND e.recurring = true")
    List<Event> findRecurringEvents();
    
    @Query("SELECT e FROM Event e WHERE e.deletedAt IS NULL AND e.parentEventId = :parentId")
    List<Event> findByParentEventId(@Param("parentId") UUID parentId);
    
    @Query("SELECT e FROM Event e WHERE e.deletedAt IS NULL AND " +
           "e.reminderSent = false AND e.reminderMinutes IS NOT NULL AND " +
           "e.startDate <= :reminderTime AND e.startDate > :now")
    List<Event> findEventsForReminder(@Param("now") LocalDateTime now, @Param("reminderTime") LocalDateTime reminderTime);
}

