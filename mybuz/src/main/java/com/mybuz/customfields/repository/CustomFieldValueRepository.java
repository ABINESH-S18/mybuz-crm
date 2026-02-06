package com.mybuz.customfields.repository;

import com.mybuz.customfields.model.CustomFieldValue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomFieldValueRepository extends JpaRepository<CustomFieldValue, UUID> {
    
    List<CustomFieldValue> findByEntityTypeAndEntityId(String entityType, UUID entityId);
    
    Optional<CustomFieldValue> findByCustomFieldIdAndEntityTypeAndEntityId(
        UUID customFieldId, String entityType, UUID entityId);
    
    void deleteByEntityTypeAndEntityId(String entityType, UUID entityId);
    
    void deleteByCustomFieldId(UUID customFieldId);
    
    @Query("SELECT cfv FROM CustomFieldValue cfv WHERE cfv.entityType = :entityType AND cfv.entityId = :entityId AND cfv.customFieldId IN (SELECT cf.id FROM CustomField cf WHERE cf.isSearchable = true)")
    List<CustomFieldValue> findSearchableValuesByEntity(@Param("entityType") String entityType, @Param("entityId") UUID entityId);
}

