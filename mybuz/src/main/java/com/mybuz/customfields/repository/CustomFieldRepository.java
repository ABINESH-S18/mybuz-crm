package com.mybuz.customfields.repository;

import com.mybuz.customfields.model.CustomField;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomFieldRepository extends JpaRepository<CustomField, UUID> {
    
    List<CustomField> findByEntityTypeAndIsActiveTrueOrderByDisplayOrderAsc(String entityType);
    
    List<CustomField> findByEntityType(String entityType);
    
    Optional<CustomField> findByFieldNameAndEntityType(String fieldName, String entityType);
    
    boolean existsByFieldNameAndEntityType(String fieldName, String entityType);
}

