package com.mybuz.favorites.repository;

import com.mybuz.favorites.model.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, UUID> {
    
    List<Favorite> findByUserIdOrderByDisplayOrderAscCreatedAtDesc(String userId);
    
    List<Favorite> findByUserIdAndEntityTypeOrderByDisplayOrderAscCreatedAtDesc(String userId, String entityType);
    
    Optional<Favorite> findByUserIdAndEntityTypeAndEntityId(String userId, String entityType, String entityId);
    
    @Query("SELECT COUNT(f) FROM Favorite f WHERE f.userId = :userId")
    Long countByUserId(@Param("userId") String userId);
    
    @Query("SELECT COUNT(f) FROM Favorite f WHERE f.userId = :userId AND f.entityType = :entityType")
    Long countByUserIdAndEntityType(@Param("userId") String userId, @Param("entityType") String entityType);
    
    void deleteByUserIdAndEntityTypeAndEntityId(String userId, String entityType, String entityId);
}

