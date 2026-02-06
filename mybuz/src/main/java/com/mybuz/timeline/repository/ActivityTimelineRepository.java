package com.mybuz.timeline.repository;

import com.mybuz.timeline.model.ActivityTimeline;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface ActivityTimelineRepository extends JpaRepository<ActivityTimeline, UUID> {
    
    Page<ActivityTimeline> findByEntityTypeAndEntityIdOrderByActivityDateDesc(
        String entityType, UUID entityId, Pageable pageable);
    
    List<ActivityTimeline> findByEntityTypeAndEntityIdOrderByActivityDateDesc(
        String entityType, UUID entityId);
    
    @Query("SELECT a FROM ActivityTimeline a WHERE a.entityType = :entityType AND a.entityId = :entityId " +
           "AND (:activityTypes IS NULL OR a.activityType IN :activityTypes) " +
           "AND (:startDate IS NULL OR a.activityDate >= :startDate) " +
           "AND (:endDate IS NULL OR a.activityDate <= :endDate) " +
           "AND (:createdBy IS NULL OR a.createdBy = :createdBy) " +
           "AND (:isImportant IS NULL OR a.isImportant = :isImportant) " +
           "AND (:isPrivate IS NULL OR a.isPrivate = :isPrivate) " +
           "AND (:searchTerm IS NULL OR LOWER(a.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(a.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "ORDER BY a.activityDate DESC")
    Page<ActivityTimeline> findWithFilters(
        @Param("entityType") String entityType,
        @Param("entityId") UUID entityId,
        @Param("activityTypes") List<ActivityTimeline.ActivityType> activityTypes,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        @Param("createdBy") String createdBy,
        @Param("isImportant") Boolean isImportant,
        @Param("isPrivate") Boolean isPrivate,
        @Param("searchTerm") String searchTerm,
        Pageable pageable);
    
    @Query("SELECT COUNT(a) FROM ActivityTimeline a WHERE a.entityType = :entityType AND a.entityId = :entityId")
    Long countByEntity(@Param("entityType") String entityType, @Param("entityId") UUID entityId);
    
    @Query("SELECT a.activityType, COUNT(a) FROM ActivityTimeline a " +
           "WHERE a.entityType = :entityType AND a.entityId = :entityId " +
           "GROUP BY a.activityType")
    List<Object[]> countByActivityType(@Param("entityType") String entityType, @Param("entityId") UUID entityId);
}

