package com.mybuz.tags.repository;

import com.mybuz.tags.model.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TagRepository extends JpaRepository<Tag, UUID> {
    
    List<Tag> findByIsActiveTrueOrderByNameAsc();
    
    List<Tag> findByEntityTypeAndIsActiveTrueOrderByNameAsc(String entityType);
    
    @Query("SELECT t FROM Tag t WHERE (t.entityType IS NULL OR t.entityType = :entityType) AND t.isActive = true ORDER BY t.name ASC")
    List<Tag> findAvailableForEntityType(@Param("entityType") String entityType);
    
    Optional<Tag> findByNameAndEntityType(String name, String entityType);
    
    boolean existsByNameAndEntityType(String name, String entityType);
    
    @Query("SELECT t FROM Tag t WHERE t.id IN (SELECT et.tagId FROM EntityTag et WHERE et.entityType = :entityType AND et.entityId = :entityId)")
    List<Tag> findByEntity(@Param("entityType") String entityType, @Param("entityId") UUID entityId);
}

