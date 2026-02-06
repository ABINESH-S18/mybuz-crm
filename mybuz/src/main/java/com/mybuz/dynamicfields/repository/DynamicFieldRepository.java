package com.mybuz.dynamicfields.repository;

import com.mybuz.dynamicfields.model.DynamicField;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DynamicFieldRepository extends JpaRepository<DynamicField, UUID> {
    
    List<DynamicField> findByEntityTypeOrderByDisplayOrderAsc(String entityType);
    
    List<DynamicField> findByEntityTypeAndIsActiveTrueOrderByDisplayOrderAsc(String entityType);
    
    Optional<DynamicField> findByEntityTypeAndFieldName(String entityType, String fieldName);
    
    boolean existsByEntityTypeAndFieldName(String entityType, String fieldName);
}

