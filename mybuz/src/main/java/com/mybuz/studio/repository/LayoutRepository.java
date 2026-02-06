package com.mybuz.studio.repository;

import com.mybuz.studio.model.Layout;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LayoutRepository extends JpaRepository<Layout, UUID> {
    
    List<Layout> findByEntityTypeAndViewType(String entityType, Layout.ViewType viewType);
    
    @Query("SELECT l FROM Layout l WHERE l.entityType = :entityType AND l.viewType = :viewType AND (:userId IS NULL OR l.userId = :userId OR l.userId IS NULL) ORDER BY l.isDefault DESC, l.createdAt DESC")
    List<Layout> findByEntityTypeAndViewTypeAndUser(@Param("entityType") String entityType, 
                                                     @Param("viewType") Layout.ViewType viewType,
                                                     @Param("userId") String userId);
    
    Optional<Layout> findByEntityTypeAndViewTypeAndIsDefaultTrue(String entityType, Layout.ViewType viewType);
    
    Optional<Layout> findByEntityTypeAndViewTypeAndUserIdAndIsDefaultTrue(String entityType, Layout.ViewType viewType, String userId);
}

