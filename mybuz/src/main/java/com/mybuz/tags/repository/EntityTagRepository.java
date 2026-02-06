package com.mybuz.tags.repository;

import com.mybuz.tags.model.EntityTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EntityTagRepository extends JpaRepository<EntityTag, UUID> {
    
    List<EntityTag> findByEntityTypeAndEntityId(String entityType, UUID entityId);
    
    boolean existsByTagIdAndEntityTypeAndEntityId(UUID tagId, String entityType, UUID entityId);
    
    void deleteByEntityTypeAndEntityId(String entityType, UUID entityId);
    
    void deleteByTagIdAndEntityTypeAndEntityId(UUID tagId, String entityType, UUID entityId);
    
    @Modifying
    @Query("DELETE FROM EntityTag et WHERE et.entityType = :entityType AND et.entityId = :entityId AND et.tagId IN :tagIds")
    void deleteByEntityAndTagIds(@Param("entityType") String entityType, 
                                 @Param("entityId") UUID entityId, 
                                 @Param("tagIds") List<UUID> tagIds);
    
    @Query("SELECT et.entityId FROM EntityTag et WHERE et.entityType = :entityType AND et.tagId IN :tagIds")
    List<UUID> findEntityIdsByTags(@Param("entityType") String entityType, @Param("tagIds") List<UUID> tagIds);
}

