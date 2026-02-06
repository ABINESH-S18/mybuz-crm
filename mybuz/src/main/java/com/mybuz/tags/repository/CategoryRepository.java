package com.mybuz.tags.repository;

import com.mybuz.tags.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {
    
    List<Category> findByIsActiveTrueOrderByDisplayOrderAsc();
    
    List<Category> findByEntityTypeAndIsActiveTrueOrderByDisplayOrderAsc(String entityType);
    
    @Query("SELECT c FROM Category c WHERE (c.entityType IS NULL OR c.entityType = :entityType) AND c.isActive = true ORDER BY c.displayOrder ASC")
    List<Category> findAvailableForEntityType(@Param("entityType") String entityType);
    
    List<Category> findByParentIdIsNullAndIsActiveTrueOrderByDisplayOrderAsc();
    
    List<Category> findByParentIdAndIsActiveTrueOrderByDisplayOrderAsc(UUID parentId);
    
    Optional<Category> findByNameAndEntityType(String name, String entityType);
    
    boolean existsByNameAndEntityType(String name, String entityType);
    
    @Query("SELECT c FROM Category c WHERE c.id IN (SELECT ec.categoryId FROM EntityCategory ec WHERE ec.entityType = :entityType AND ec.entityId = :entityId)")
    List<Category> findByEntity(@Param("entityType") String entityType, @Param("entityId") UUID entityId);
}

