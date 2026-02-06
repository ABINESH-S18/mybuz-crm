package com.mybuz.activity.repository;

import com.mybuz.activity.model.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, UUID> {

       @Query("SELECT a FROM Activity a WHERE a.deletedAt IS NULL AND TYPE(a) = :activityType")
       List<Activity> findByActivityType(@Param("activityType") Class<? extends Activity> activityType);

       Optional<Activity> findByIdAndDeletedAtIsNull(UUID id);

       List<Activity> findByDeletedAtIsNull();

       @Query("SELECT a FROM Activity a WHERE a.deletedAt IS NULL AND " +
                     "a.relatedModule = :module AND a.relatedId = :relatedId")
       List<Activity> findByRelatedEntity(@Param("module") String module, @Param("relatedId") UUID relatedId);

       @Query("SELECT a FROM Activity a WHERE a.deletedAt IS NULL AND a.assignedUserId = :userId")
       List<Activity> findByAssignedUserId(@Param("userId") UUID userId);

       @Query("SELECT a FROM Activity a WHERE a.deletedAt IS NULL AND " +
                     "(LOWER(a.subject) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
                     "LOWER(a.description) LIKE LOWER(CONCAT('%', :search, '%')))")
       List<Activity> searchActivities(@Param("search") String search);

       @Query("SELECT a FROM Activity a WHERE a.deletedAt IS NULL AND a.dueDate BETWEEN :start AND :end")
       List<Activity> findByDueDateBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

       @Query("SELECT a FROM Activity a WHERE a.deletedAt IS NULL AND a.status = :status")
       List<Activity> findByStatus(@Param("status") String status);

       @Query("SELECT a FROM Activity a WHERE a.deletedAt IS NULL AND a.priority = :priority")
       List<Activity> findByPriority(@Param("priority") String priority);

       @Query("""
                     SELECT a FROM Activity a
                     WHERE a.deletedAt IS NULL
                     AND (:type IS NULL OR a.class = :type)
                     AND (:status IS NULL OR a.status = :status)
                     AND (:priority IS NULL OR a.priority = :priority)
                     ORDER BY a.createdAt DESC
                     """)
       List<Activity> filterActivities(
                     @Param("type") Class<? extends Activity> type,
                     @Param("search") String search, // search not used in this simplified version for debugging
                     @Param("status") String status,
                     @Param("priority") String priority);

}
