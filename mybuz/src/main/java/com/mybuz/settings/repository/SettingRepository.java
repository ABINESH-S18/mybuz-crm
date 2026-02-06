package com.mybuz.settings.repository;

import com.mybuz.settings.model.Setting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SettingRepository extends JpaRepository<Setting, UUID> {
    
    Optional<Setting> findByIdAndDeletedAtIsNull(UUID id);
    
    List<Setting> findByDeletedAtIsNull();
    
    @Query("SELECT s FROM Setting s WHERE s.deletedAt IS NULL AND s.category = :category ORDER BY s.sortOrder ASC, s.key ASC")
    List<Setting> findByCategory(@Param("category") String category);
    
    @Query("SELECT s FROM Setting s WHERE s.deletedAt IS NULL AND s.category = :category AND s.key = :key")
    Optional<Setting> findByCategoryAndKey(@Param("category") String category, @Param("key") String key);
    
    @Query("SELECT s FROM Setting s WHERE s.deletedAt IS NULL AND s.isPublic = true")
    List<Setting> findPublicSettings();
    
    @Query("SELECT DISTINCT s.category FROM Setting s WHERE s.deletedAt IS NULL ORDER BY s.category ASC")
    List<String> findDistinctCategories();
    
    @Query("SELECT s FROM Setting s WHERE s.deletedAt IS NULL AND s.groupName = :groupName ORDER BY s.sortOrder ASC, s.key ASC")
    List<Setting> findByGroupName(@Param("groupName") String groupName);
    
    @Query("SELECT s FROM Setting s WHERE s.deletedAt IS NULL AND " +
           "(LOWER(s.category) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.key) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(s.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Setting> searchSettings(@Param("search") String search);
}

