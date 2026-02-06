package com.mybuz.notification.repository;

import com.mybuz.notification.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    
    List<Notification> findByUserIdOrderByCreatedAtDesc(UUID userId);
    
    @Query("SELECT n FROM Notification n WHERE n.userId = :userId AND n.isRead = false ORDER BY n.createdAt DESC")
    List<Notification> findUnreadByUserId(@Param("userId") UUID userId);
    
    @Query("SELECT n FROM Notification n WHERE n.userId = :userId AND n.type = :type ORDER BY n.createdAt DESC")
    List<Notification> findByUserIdAndType(@Param("userId") UUID userId, @Param("type") String type);
    
    @Query("SELECT n FROM Notification n WHERE n.userId = :userId AND n.channel = :channel ORDER BY n.createdAt DESC")
    List<Notification> findByUserIdAndChannel(@Param("userId") UUID userId, @Param("channel") String channel);
    
    @Query("SELECT n FROM Notification n WHERE n.userId = :userId AND n.priority = :priority ORDER BY n.createdAt DESC")
    List<Notification> findByUserIdAndPriority(@Param("userId") UUID userId, @Param("priority") String priority);
    
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.userId = :userId AND n.isRead = false")
    Long countUnreadByUserId(@Param("userId") UUID userId);
    
    @Query("SELECT n FROM Notification n WHERE n.userId = :userId AND " +
           "(LOWER(n.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(n.message) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY n.createdAt DESC")
    List<Notification> searchByUserId(@Param("userId") UUID userId, @Param("search") String search);
    
    @Query("SELECT n FROM Notification n WHERE n.relatedType = :relatedType AND n.relatedId = :relatedId")
    List<Notification> findByRelatedTypeAndRelatedId(@Param("relatedType") String relatedType, 
                                                       @Param("relatedId") UUID relatedId);
    
    @Query("SELECT n FROM Notification n WHERE n.expiresAt IS NOT NULL AND n.expiresAt < :now")
    List<Notification> findExpiredNotifications(@Param("now") LocalDateTime now);
}

